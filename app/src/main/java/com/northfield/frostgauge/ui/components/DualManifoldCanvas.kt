package com.northfield.frostgauge.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.frostgauge.R
import com.northfield.frostgauge.domain.ChargeDiagnosis
import com.northfield.frostgauge.domain.ChargeVerdict
import com.northfield.frostgauge.domain.RefrigerantSpec
import com.northfield.frostgauge.domain.UnitSystem
import com.northfield.frostgauge.ui.UnitFormatter
import com.northfield.frostgauge.ui.theme.CautionAmber
import com.northfield.frostgauge.ui.theme.CryoCyanBright
import com.northfield.frostgauge.ui.theme.GaugeBezelDark
import com.northfield.frostgauge.ui.theme.GaugeTrackDark
import com.northfield.frostgauge.ui.theme.OptimalEmerald
import com.northfield.frostgauge.ui.theme.ThermalCoralBright
import com.northfield.frostgauge.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DualManifoldDeck(
    spec: RefrigerantSpec,
    suctionPsig: Double,
    liquidPsig: Double,
    diagnosis: ChargeDiagnosis,
    unitSystem: UnitSystem,
    onSuctionChange: (Double) -> Unit,
    onLiquidChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val healthColor by animateColorAsState(
        targetValue =
            when (diagnosis.verdict) {
                ChargeVerdict.OPTIMAL -> OptimalEmerald
                ChargeVerdict.LOW_LOAD, ChargeVerdict.RESTRICTION -> CautionAmber
                ChargeVerdict.UNDERCHARGED, ChargeVerdict.OVERCHARGED -> ThermalCoralBright
            },
        label = "chargeHealthColor",
    )
    val animatedHealth by animateFloatAsState(
        targetValue = diagnosis.healthScore.coerceIn(0.05f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chargeHealthArc",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ManifoldDialCard(
                    title = stringResource(R.string.manifold_suction_title),
                    pressurePsig = suctionPsig,
                    minPsig = -25.0,
                    maxPsig = spec.maxLowSidePsig,
                    stepPsig = 1.0,
                    satPrimaryLabel = stringResource(R.string.manifold_dew_sat),
                    satPrimaryTempF = diagnosis.suctionDewTempF,
                    glideF = diagnosis.suctionGlideF,
                    accentColor = CryoCyanBright,
                    unitSystem = unitSystem,
                    onPressureChange = onSuctionChange,
                    dialTag = "dial_suction",
                    minusTag = "btn_suction_minus",
                    plusTag = "btn_suction_plus",
                    modifier = Modifier.weight(1f),
                )

                ManifoldDialCard(
                    title = stringResource(R.string.manifold_liquid_title),
                    pressurePsig = liquidPsig,
                    minPsig = 0.0,
                    maxPsig = spec.maxHighSidePsig,
                    stepPsig = 5.0,
                    satPrimaryLabel = stringResource(R.string.manifold_bubble_sat),
                    satPrimaryTempF = diagnosis.liquidBubbleTempF,
                    glideF = diagnosis.liquidGlideF,
                    accentColor = ThermalCoralBright,
                    unitSystem = unitSystem,
                    onPressureChange = onLiquidChange,
                    dialTag = "dial_liquid",
                    minusTag = "btn_liquid_minus",
                    plusTag = "btn_liquid_plus",
                    modifier = Modifier.weight(1f),
                )
            }

            ChargeHealthBridgeBar(
                verdict = diagnosis.verdict,
                healthScore = animatedHealth,
                healthColor = healthColor,
                superheatText = UnitFormatter.deltaTemp(diagnosis.superheatF, unitSystem),
                subcoolingText = UnitFormatter.deltaTemp(diagnosis.subcoolingF, unitSystem),
            )
        }
    }
}

@Composable
private fun ManifoldDialCard(
    title: String,
    pressurePsig: Double,
    minPsig: Double,
    maxPsig: Double,
    stepPsig: Double,
    satPrimaryLabel: String,
    satPrimaryTempF: Double,
    glideF: Double,
    accentColor: Color,
    unitSystem: UnitSystem,
    onPressureChange: (Double) -> Unit,
    dialTag: String,
    minusTag: String,
    plusTag: String,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val normalized = ((pressurePsig - minPsig) / (maxPsig - minPsig)).toFloat().coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = normalized,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dialSweep",
    )

    Column(
        modifier =
            modifier
                .background(GaugeBezelDark, RoundedCornerShape(18.dp))
                .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        GaugeDialRing(
            pressurePsig = pressurePsig,
            minPsig = minPsig,
            maxPsig = maxPsig,
            animatedSweep = animatedSweep,
            glideF = glideF,
            accentColor = accentColor,
            unitSystem = unitSystem,
            dialTag = dialTag,
            onPressureChange = onPressureChange,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$satPrimaryLabel ${UnitFormatter.temp(satPrimaryTempF, unitSystem)}",
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = Color(0xFFE8F0F8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val subText =
            if (glideF >= 0.5) {
                "${stringResource(R.string.manifold_glide_band)} ${UnitFormatter.deltaTemp(glideF, unitSystem)}"
            } else {
                stringResource(R.string.manifold_azeotrope_badge)
            }
        Text(
            text = subText,
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = if (glideF >= 0.5) CautionAmber else Color(0xFF7B93AB),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        DialStepButtons(
            pressurePsig = pressurePsig,
            minPsig = minPsig,
            maxPsig = maxPsig,
            stepPsig = stepPsig,
            minusTag = minusTag,
            plusTag = plusTag,
            onPressureChange = onPressureChange,
        )
    }
}

@Composable
private fun DialStepButtons(
    pressurePsig: Double,
    minPsig: Double,
    maxPsig: Double,
    stepPsig: Double,
    minusTag: String,
    plusTag: String,
    onPressureChange: (Double) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPressureChange((pressurePsig - stepPsig).coerceIn(minPsig, maxPsig))
            },
            modifier = Modifier.size(48.dp).testTag(minusTag),
        ) {
            Icon(Icons.Default.Remove, contentDescription = minusTag)
        }
        FilledTonalIconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPressureChange((pressurePsig + stepPsig).coerceIn(minPsig, maxPsig))
            },
            modifier = Modifier.size(48.dp).testTag(plusTag),
        ) {
            Icon(Icons.Default.Add, contentDescription = plusTag)
        }
    }
}

@Composable
private fun GaugeDialRing(
    pressurePsig: Double,
    minPsig: Double,
    maxPsig: Double,
    animatedSweep: Float,
    glideF: Double,
    accentColor: Color,
    unitSystem: UnitSystem,
    dialTag: String,
    onPressureChange: (Double) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val latestPressure by rememberUpdatedState(pressurePsig)
    val latestOnPressureChange by rememberUpdatedState(onPressureChange)
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val numericStyle =
        MaterialTheme.typography.headlineMedium.tabular().let { base ->
            if (fontScale > 1.2f) base.copy(fontSize = base.fontSize / fontScale * 1.2f) else base
        }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .widthIn(min = 112.dp, max = 148.dp)
                .aspectRatio(1f)
                .testTag(dialTag)
                .pointerInput(minPsig, maxPsig) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        val sensitivity = (maxPsig - minPsig) / 220.0
                        val current = latestPressure
                        val next = (current + dragAmount * sensitivity).coerceIn(minPsig, maxPsig)
                        if (next.roundToInt() != current.roundToInt()) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        latestOnPressureChange(next)
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        DialRingArcCanvas(
            animatedSweep = animatedSweep,
            glideF = glideF,
            accentColor = accentColor,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 18.dp),
        ) {
            Text(
                text = UnitFormatter.pressureValueOnly(pressurePsig, unitSystem),
                style = numericStyle,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = UnitFormatter.pressureUnit(unitSystem),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF9BB1C7),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DialRingArcCanvas(
    animatedSweep: Float,
    glideF: Double,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 11.dp.toPx()
        val inset = strokeWidth / 2f + 4.dp.toPx()
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = GaugeTrackDark,
            startAngle = 140f,
            sweepAngle = 260f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        if (glideF >= 0.6) {
            val glideSpan = ((glideF / 25.0) * 24.0).toFloat().coerceIn(6f, 28f)
            val glideStart = (140f + animatedSweep * 260f - glideSpan).coerceAtLeast(140f)
            drawArc(
                color = CautionAmber.copy(alpha = 0.7f),
                startAngle = glideStart,
                sweepAngle = glideSpan,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth + 3.dp.toPx(), cap = StrokeCap.Butt),
            )
        }
        drawArc(
            color = accentColor,
            startAngle = 140f,
            sweepAngle = 260f * animatedSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.width / 2f - 2.dp.toPx()
        val innerR = outerR - 6.dp.toPx()
        for (i in 0..10) {
            val rad = (140.0 + (260.0 * i / 10.0)) * PI / 180.0
            drawLine(
                color = Color(0xFF47607A),
                start = anglePoint(center, innerR, rad),
                end = anglePoint(center, outerR, rad),
                strokeWidth = 1.5.dp.toPx(),
            )
        }
        val needleRad = (140.0 + 260.0 * animatedSweep) * PI / 180.0
        val needleR = (size.width - inset * 2f) / 2f
        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = anglePoint(center, needleR, needleRad))
    }
}

@Composable
private fun ChargeHealthBridgeBar(
    verdict: ChargeVerdict,
    healthScore: Float,
    healthColor: Color,
    superheatText: String,
    subcoolingText: String,
) {
    val verdictTitle =
        when (verdict) {
            ChargeVerdict.OPTIMAL -> stringResource(R.string.verdict_optimal)
            ChargeVerdict.UNDERCHARGED -> stringResource(R.string.verdict_undercharged)
            ChargeVerdict.OVERCHARGED -> stringResource(R.string.verdict_overcharged)
            ChargeVerdict.RESTRICTION -> stringResource(R.string.verdict_restriction)
            ChargeVerdict.LOW_LOAD -> stringResource(R.string.verdict_low_load)
        }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(GaugeBezelDark, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.size(10.dp).background(healthColor, CircleShape))
                Text(
                    text = verdictTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = healthColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("txt_charge_verdict"),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(7.dp)) {
                drawLine(
                    color = GaugeTrackDark,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = healthColor,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width * healthScore, size.height / 2f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round,
                )
            }
        }
        Spacer(modifier = Modifier.widthIn(min = 12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "SH $superheatText",
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = CryoCyanBright,
                modifier = Modifier.testTag("txt_superheat_value"),
            )
            Text(
                text = "SC $subcoolingText",
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = ThermalCoralBright,
                modifier = Modifier.testTag("txt_subcooling_value"),
            )
        }
    }
}

private fun anglePoint(
    center: Offset,
    radius: Float,
    angleRad: Double,
): Offset =
    Offset(
        x = center.x + (radius * cos(angleRad)).toFloat(),
        y = center.y + (radius * sin(angleRad)).toFloat(),
    )
