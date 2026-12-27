package com.northfield.frostgauge.domain

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow

object PtEngine {
    private const val SEA_LEVEL_PSIA = 14.696
    private const val KPA_PER_PSI = 6.894757
    private const val BAR_PER_KPA = 0.01

    fun atmosphericPsia(elevationFt: Int): Double {
        val clampedFt = elevationFt.coerceIn(0, 14_000)
        return SEA_LEVEL_PSIA * (1.0 - 6.8753e-6 * clampedFt).pow(5.2559)
    }

    fun fahrenheitToCelsius(tempF: Double): Double = (tempF - 32.0) * 5.0 / 9.0

    fun celsiusToFahrenheit(tempC: Double): Double = tempC * 9.0 / 5.0 + 32.0

    fun psigToBarGauge(psig: Double): Double = psig * KPA_PER_PSI * BAR_PER_KPA

    fun barGaugeToPsig(barGauge: Double): Double = barGauge / (KPA_PER_PSI * BAR_PER_KPA)

    fun saturationPressurePsig(
        curve: AntoineCurve,
        tempF: Double,
        elevationFt: Int = 0,
    ): Double {
        val tempC = fahrenheitToCelsius(tempF)
        val denom = (tempC + curve.c).coerceAtLeast(5.0)
        val pKpa = 10.0.pow(curve.a - curve.b / denom)
        val pPsia = pKpa / KPA_PER_PSI
        return pPsia - atmosphericPsia(elevationFt)
    }

    fun saturationTempF(
        curve: AntoineCurve,
        pressurePsig: Double,
        elevationFt: Int = 0,
    ): Double {
        val pPsia = (pressurePsig + atmosphericPsia(elevationFt)).coerceAtLeast(0.5)
        val pKpa = pPsia * KPA_PER_PSI
        val logP = log10(pKpa)
        val denom = (curve.a - logP).coerceAtLeast(0.15)
        val tempC = (curve.b / denom) - curve.c
        return celsiusToFahrenheit(tempC)
    }

    fun generatePtTable(
        spec: RefrigerantSpec,
        elevationFt: Int = 0,
        startTempF: Int = -20,
        endTempF: Int = 140,
        stepF: Int = 4,
    ): List<PtRow> {
        val rows = ArrayList<PtRow>()
        var t = startTempF
        while (t <= endTempF) {
            val tf = t.toDouble()
            val bubblePsig = saturationPressurePsig(spec.bubbleCurve, tf, elevationFt)
            val dewPsig = saturationPressurePsig(spec.dewCurve, tf, elevationFt)
            val bubbleAtTemp = saturationTempF(spec.bubbleCurve, bubblePsig, elevationFt)
            val dewAtBubbleP = saturationTempF(spec.dewCurve, bubblePsig, elevationFt)
            rows.add(
                PtRow(
                    tempF = tf,
                    tempC = fahrenheitToCelsius(tf),
                    bubblePsig = bubblePsig,
                    dewPsig = dewPsig,
                    bubbleBar = psigToBarGauge(bubblePsig),
                    dewBar = psigToBarGauge(dewPsig),
                    glideF = abs(dewAtBubbleP - bubbleAtTemp),
                ),
            )
            t += stepF
        }
        return rows
    }

    fun targetFixedOrificeSuperheatF(
        indoorWetBulbF: Double,
        outdoorDryBulbF: Double,
    ): Double {
        val raw = ((3.0 * indoorWetBulbF) - 80.0 - outdoorDryBulbF) / 2.0
        return raw.coerceIn(5.0, 40.0)
    }

    fun diagnose(
        spec: RefrigerantSpec,
        readings: ManifoldReadings,
        elevationFt: Int = 0,
    ): ChargeDiagnosis {
        val suctionDewF = saturationTempF(spec.dewCurve, readings.suctionPsig, elevationFt)
        val suctionBubbleF = saturationTempF(spec.bubbleCurve, readings.suctionPsig, elevationFt)
        val liquidBubbleF = saturationTempF(spec.bubbleCurve, readings.liquidPsig, elevationFt)
        val liquidDewF = saturationTempF(spec.dewCurve, readings.liquidPsig, elevationFt)

        // Superheat references Vapor Dew Point; Subcooling references Liquid Bubble Point
        val superheatF = readings.suctionLineTempF - suctionDewF
        val subcoolingF = liquidBubbleF - readings.liquidLineTempF

        val rawFixedTarget =
            ((3.0 * readings.indoorWetBulbF) - 80.0 - readings.outdoorDryBulbF) / 2.0
        val targetSh =
            if (readings.meteringType == MeteringType.FIXED_ORIFICE) {
                rawFixedTarget.coerceIn(5.0, 40.0)
            } else {
                10.0
            }

        val verdict =
            ChargeVerdictEvaluator.evaluate(
                VerdictContext(
                    meteringType = readings.meteringType,
                    superheatF = superheatF,
                    subcoolingF = subcoolingF,
                    targetSh = targetSh,
                    targetSc = readings.targetSubcoolingF,
                    rawFixedTarget = rawFixedTarget,
                ),
            )

        val healthScore =
            ChargeVerdictEvaluator.computeHealthScore(
                meteringType = readings.meteringType,
                superheatF = superheatF,
                subcoolingF = subcoolingF,
                targetSh = targetSh,
                targetSc = readings.targetSubcoolingF,
            )

        return ChargeDiagnosis(
            verdict = verdict,
            superheatF = superheatF,
            subcoolingF = subcoolingF,
            targetSuperheatF = targetSh,
            targetSubcoolingF = readings.targetSubcoolingF,
            suctionDewTempF = suctionDewF,
            suctionBubbleTempF = suctionBubbleF,
            liquidBubbleTempF = liquidBubbleF,
            liquidDewTempF = liquidDewF,
            suctionGlideF = abs(suctionDewF - suctionBubbleF),
            liquidGlideF = abs(liquidDewF - liquidBubbleF),
            healthScore = healthScore,
        )
    }
}

private data class VerdictContext(
    val meteringType: MeteringType,
    val superheatF: Double,
    val subcoolingF: Double,
    val targetSh: Double,
    val targetSc: Double,
    val rawFixedTarget: Double,
)

private object ChargeVerdictEvaluator {
    fun evaluate(ctx: VerdictContext): ChargeVerdict =
        when {
            ctx.meteringType == MeteringType.FIXED_ORIFICE && ctx.rawFixedTarget < 5.0 -> ChargeVerdict.LOW_LOAD
            ctx.meteringType == MeteringType.TXV -> evaluateTxv(ctx.superheatF, ctx.subcoolingF, ctx.targetSc)
            else -> evaluateFixedOrifice(ctx.superheatF, ctx.subcoolingF, ctx.targetSh, ctx.targetSc)
        }

    private fun evaluateTxv(
        superheatF: Double,
        subcoolingF: Double,
        targetSc: Double,
    ): ChargeVerdict {
        val scDelta = subcoolingF - targetSc
        return when {
            abs(scDelta) <= 3.0 && superheatF in 6.0..18.0 -> ChargeVerdict.OPTIMAL
            scDelta < -3.0 -> ChargeVerdict.UNDERCHARGED
            scDelta > 3.5 && superheatF < 16.0 -> ChargeVerdict.OVERCHARGED
            superheatF > 20.0 -> ChargeVerdict.RESTRICTION
            else -> ChargeVerdict.OPTIMAL
        }
    }

    private fun evaluateFixedOrifice(
        superheatF: Double,
        subcoolingF: Double,
        targetSh: Double,
        targetSc: Double,
    ): ChargeVerdict {
        val shDelta = superheatF - targetSh
        return when {
            abs(shDelta) <= 4.0 -> ChargeVerdict.OPTIMAL
            shDelta > 4.0 && subcoolingF >= targetSc - 1.5 -> ChargeVerdict.RESTRICTION
            shDelta > 4.0 -> ChargeVerdict.UNDERCHARGED
            else -> ChargeVerdict.OVERCHARGED
        }
    }

    fun computeHealthScore(
        meteringType: MeteringType,
        superheatF: Double,
        subcoolingF: Double,
        targetSh: Double,
        targetSc: Double,
    ): Float {
        val primaryDelta =
            if (meteringType == MeteringType.TXV) {
                abs(subcoolingF - targetSc)
            } else {
                abs(superheatF - targetSh)
            }
        val penalty = (primaryDelta / 15.0).coerceIn(0.0, 1.0)
        return (1.0 - penalty).toFloat()
    }
}
