package com.northfield.frostgauge

import com.northfield.frostgauge.domain.ChargeVerdict
import com.northfield.frostgauge.domain.ManifoldReadings
import com.northfield.frostgauge.domain.MeteringType
import com.northfield.frostgauge.domain.PtEngine
import com.northfield.frostgauge.domain.RefrigerantCatalog
import com.northfield.frostgauge.domain.SafetyClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PtEngineTest {
    @Test
    fun catalogHas32UniqueRefrigerantsWithA2lFlags() {
        val all = RefrigerantCatalog.all
        assertTrue("Expected >= 30 refrigerants", all.size >= 30)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertEquals(all.size, all.map { it.code }.toSet().size)
        assertEquals(SafetyClass.A2L, RefrigerantCatalog.findById("r454b").safetyClass)
        assertEquals(SafetyClass.A2L, RefrigerantCatalog.findById("r32").safetyClass)
        assertEquals(SafetyClass.A1, RefrigerantCatalog.findById("r410a").safetyClass)
    }

    @Test
    fun bidirectionalPtRoundtripIsAccurate() {
        for (spec in RefrigerantCatalog.all) {
            val pressure = PtEngine.saturationPressurePsig(spec.bubbleCurve, 40.0, elevationFt = 0)
            val roundtripTemp = PtEngine.saturationTempF(spec.bubbleCurve, pressure, elevationFt = 0)
            assertEquals("Roundtrip failed for ${spec.code}", 40.0, roundtripTemp, 0.1)
        }
    }

    @Test
    fun zeotropicBlendSeparatesBubbleAndDewPoints() {
        val r407c = RefrigerantCatalog.findById("r407c")
        val psig = 65.0
        val bubble = PtEngine.saturationTempF(r407c.bubbleCurve, psig)
        val dew = PtEngine.saturationTempF(r407c.dewCurve, psig)
        assertTrue("R-407C dew ($dew) should exceed bubble ($bubble)", dew > bubble + 5.0)

        val r32 = RefrigerantCatalog.findById("r32")
        val r32Bubble = PtEngine.saturationTempF(r32.bubbleCurve, 120.0)
        val r32Dew = PtEngine.saturationTempF(r32.dewCurve, 120.0)
        assertEquals(r32Bubble, r32Dew, 0.01)
    }

    @Test
    fun elevationCompensationIncreasesGaugePressureAtAltitude() {
        val r454b = RefrigerantCatalog.findById("r454b")
        val seaLevel = PtEngine.saturationPressurePsig(r454b.dewCurve, 40.0, elevationFt = 0)
        val denver = PtEngine.saturationPressurePsig(r454b.dewCurve, 40.0, elevationFt = 5280)
        assertTrue("Denver PSIG ($denver) should exceed sea level ($seaLevel)", denver > seaLevel + 1.5)
    }

    @Test
    fun txvChargeVerdictDetectsOptimalUnderchargedAndOvercharged() {
        val r454b = RefrigerantCatalog.findById("r454b")
        val optimal =
            PtEngine.diagnose(
                spec = r454b,
                readings =
                    ManifoldReadings(
                        suctionPsig = 106.5,
                        liquidPsig = 345.0,
                        suctionLineTempF = 51.0,
                        liquidLineTempF = 100.0,
                        meteringType = MeteringType.TXV,
                        targetSubcoolingF = 10.0,
                        indoorWetBulbF = 65.0,
                        outdoorDryBulbF = 85.0,
                    ),
            )
        assertEquals(ChargeVerdict.OPTIMAL, optimal.verdict)

        val under =
            PtEngine.diagnose(
                spec = r454b,
                readings =
                    ManifoldReadings(
                        suctionPsig = 85.0,
                        liquidPsig = 290.0,
                        suctionLineTempF = 58.0,
                        liquidLineTempF = 92.0,
                        meteringType = MeteringType.TXV,
                        targetSubcoolingF = 10.0,
                        indoorWetBulbF = 65.0,
                        outdoorDryBulbF = 85.0,
                    ),
            )
        assertEquals(ChargeVerdict.UNDERCHARGED, under.verdict)

        val over =
            PtEngine.diagnose(
                spec = r454b,
                readings =
                    ManifoldReadings(
                        suctionPsig = 115.0,
                        liquidPsig = 385.0,
                        suctionLineTempF = 53.0,
                        liquidLineTempF = 95.0,
                        meteringType = MeteringType.TXV,
                        targetSubcoolingF = 10.0,
                        indoorWetBulbF = 65.0,
                        outdoorDryBulbF = 85.0,
                    ),
            )
        assertEquals(ChargeVerdict.OVERCHARGED, over.verdict)
    }

    @Test
    fun fixedOrificeTargetSuperheatFollowsStandardCurveAndLowLoadGuard() {
        val target = PtEngine.targetFixedOrificeSuperheatF(indoorWetBulbF = 66.0, outdoorDryBulbF = 86.0)
        assertEquals(16.0, target, 0.01)

        val r22 = RefrigerantCatalog.findById("r22")
        val lowLoad =
            PtEngine.diagnose(
                spec = r22,
                readings =
                    ManifoldReadings(
                        suctionPsig = 68.5,
                        liquidPsig = 226.4,
                        suctionLineTempF = 52.0,
                        liquidLineTempF = 100.0,
                        meteringType = MeteringType.FIXED_ORIFICE,
                        targetSubcoolingF = 10.0,
                        indoorWetBulbF = 50.0,
                        outdoorDryBulbF = 95.0,
                    ),
            )
        assertEquals(ChargeVerdict.LOW_LOAD, lowLoad.verdict)
    }
}
