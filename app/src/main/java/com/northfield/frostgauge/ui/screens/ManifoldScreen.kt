package com.northfield.frostgauge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.frostgauge.R
import com.northfield.frostgauge.domain.ChargeVerdict
import com.northfield.frostgauge.domain.MeteringType
import com.northfield.frostgauge.domain.UnitSystem
import com.northfield.frostgauge.ui.FrostGaugeUiState
import com.northfield.frostgauge.ui.UnitFormatter
import com.northfield.frostgauge.ui.components.DualManifoldDeck
import com.northfield.frostgauge.ui.theme.tabular

@Composable
fun ManifoldScreen(
    state: FrostGaugeUiState,
    onSuctionPsigChange: (Double) -> Unit,
    onLiquidPsigChange: (Double) -> Unit,
    onSuctionTempChange: (Double) -> Unit,
    onLiquidTempChange: (Double) -> Unit,
    onMeteringChange: (MeteringType) -> Unit,
    onTargetScChange: (Double) -> Unit,
    onIndoorWbChange: (Double) -> Unit,
    onOutdoorDbChange: (Double) -> Unit,
    onOpenSaveTicket: () -> Unit,
    onOpenAiScan: () -> Unit,
    onToggleRooftopHud: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unit = state.settings.unitSystem
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DualManifoldDeck(
            spec = state.activeRefrigerant,
            suctionPsig = state.settings.suctionPsig,
            liquidPsig = state.settings.liquidPsig,
            diagnosis = state.diagnosis,
            unitSystem = unit,
            onSuctionChange = onSuctionPsigChange,
            onLiquidChange = onLiquidPsigChange,
        )

        LineTemperatureRow(
            suctionLineTempF = state.settings.suctionLineTempF,
            liquidLineTempF = state.settings.liquidLineTempF,
            unitSystem = unit,
            onSuctionTempChange = onSuctionTempChange,
            onLiquidTempChange = onLiquidTempChange,
        )

        MeteringAndTargetCard(
            meteringType = state.settings.meteringType,
            targetScF = state.settings.targetSubcoolingF,
            indoorWbF = state.settings.indoorWetBulbF,
            outdoorDbF = state.settings.outdoorDryBulbF,
            targetShF = state.diagnosis.targetSuperheatF,
            unitSystem = unit,
            onMeteringChange = onMeteringChange,
            onTargetScChange = onTargetScChange,
            onIndoorWbChange = onIndoorWbChange,
            onOutdoorDbChange = onOutdoorDbChange,
        )

        VerdictGuidanceCard(
            verdict = state.diagnosis.verdict,
            isRooftopPinned = state.isRooftopHudPinned,
            onSaveTicket = onOpenSaveTicket,
            onOpenAiScan = onOpenAiScan,
            onToggleRooftopHud = onToggleRooftopHud,
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun LineTemperatureRow(
    suctionLineTempF: Double,
    liquidLineTempF: Double,
    unitSystem: UnitSystem,
    onSuctionTempChange: (Double) -> Unit,
    onLiquidTempChange: (Double) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TempStepperCard(
            label = stringResource(R.string.manifold_suction_line_temp),
            tempText = UnitFormatter.temp(suctionLineTempF, unitSystem),
            onMinus = { onSuctionTempChange(suctionLineTempF - 1.0) },
            onPlus = { onSuctionTempChange(suctionLineTempF + 1.0) },
            minusTag = "btn_suction_temp_minus",
            plusTag = "btn_suction_temp_plus",
            modifier = Modifier.weight(1f),
        )
        TempStepperCard(
            label = stringResource(R.string.manifold_liquid_line_temp),
            tempText = UnitFormatter.temp(liquidLineTempF, unitSystem),
            onMinus = { onLiquidTempChange(liquidLineTempF - 1.0) },
            onPlus = { onLiquidTempChange(liquidLineTempF + 1.0) },
            minusTag = "btn_liquid_temp_minus",
            plusTag = "btn_liquid_temp_plus",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TempStepperCard(
    label: String,
    tempText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusTag: String,
    plusTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = tempText,
                style = MaterialTheme.typography.headlineSmall.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FilledTonalIconButton(
                    onClick = onMinus,
                    modifier = Modifier.size(48.dp).testTag(minusTag),
                ) {
                    Icon(Icons.Default.Remove, contentDescription = minusTag)
                }
                FilledTonalIconButton(
                    onClick = onPlus,
                    modifier = Modifier.size(48.dp).testTag(plusTag),
                ) {
                    Icon(Icons.Default.Add, contentDescription = plusTag)
                }
            }
        }
    }
}

@Composable
private fun MeteringAndTargetCard(
    meteringType: MeteringType,
    targetScF: Double,
    indoorWbF: Double,
    outdoorDbF: Double,
    targetShF: Double,
    unitSystem: UnitSystem,
    onMeteringChange: (MeteringType) -> Unit,
    onTargetScChange: (Double) -> Unit,
    onIndoorWbChange: (Double) -> Unit,
    onOutdoorDbChange: (Double) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.manifold_metering_device),
                    style = MaterialTheme.typography.titleSmall,
                )
                val targetValue =
                    if (meteringType == MeteringType.TXV) {
                        val sc = UnitFormatter.deltaTemp(targetScF, unitSystem)
                        "${stringResource(R.string.manifold_target_sc)} $sc"
                    } else {
                        val sh = UnitFormatter.deltaTemp(targetShF, unitSystem)
                        "${stringResource(R.string.manifold_target_sh)} $sh"
                    }
                Text(
                    text = targetValue,
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = meteringType == MeteringType.TXV,
                    onClick = { onMeteringChange(MeteringType.TXV) },
                    label = { Text(stringResource(R.string.manifold_txv)) },
                    modifier = Modifier.testTag("btn_metering_txv"),
                )
                FilterChip(
                    selected = meteringType == MeteringType.FIXED_ORIFICE,
                    onClick = { onMeteringChange(MeteringType.FIXED_ORIFICE) },
                    label = { Text(stringResource(R.string.manifold_fixed_orifice)) },
                    modifier = Modifier.testTag("btn_metering_fixed"),
                )
            }
            if (meteringType == MeteringType.TXV) {
                InlineCompactStepper(
                    label = stringResource(R.string.manifold_target_sc_input),
                    valueText = UnitFormatter.deltaTemp(targetScF, unitSystem),
                    onMinus = { onTargetScChange(targetScF - 1.0) },
                    onPlus = { onTargetScChange(targetScF + 1.0) },
                )
            } else {
                InlineCompactStepper(
                    label = stringResource(R.string.manifold_indoor_wb),
                    valueText = UnitFormatter.temp(indoorWbF, unitSystem),
                    onMinus = { onIndoorWbChange(indoorWbF - 1.0) },
                    onPlus = { onIndoorWbChange(indoorWbF + 1.0) },
                )
                InlineCompactStepper(
                    label = stringResource(R.string.manifold_outdoor_db),
                    valueText = UnitFormatter.temp(outdoorDbF, unitSystem),
                    onMinus = { onOutdoorDbChange(outdoorDbF - 2.0) },
                    onPlus = { onOutdoorDbChange(outdoorDbF + 2.0) },
                )
            }
        }
    }
}

@Composable
private fun InlineCompactStepper(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilledTonalIconButton(onClick = onMinus, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Remove, contentDescription = label)
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
            )
            FilledTonalIconButton(onClick = onPlus, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Add, contentDescription = label)
            }
        }
    }
}

@Composable
private fun VerdictGuidanceCard(
    verdict: ChargeVerdict,
    isRooftopPinned: Boolean,
    onSaveTicket: () -> Unit,
    onOpenAiScan: () -> Unit,
    onToggleRooftopHud: () -> Unit,
) {
    val detailRes =
        when (verdict) {
            ChargeVerdict.OPTIMAL -> R.string.verdict_optimal_detail
            ChargeVerdict.UNDERCHARGED -> R.string.verdict_undercharged_detail
            ChargeVerdict.OVERCHARGED -> R.string.verdict_overcharged_detail
            ChargeVerdict.RESTRICTION -> R.string.verdict_restriction_detail
            ChargeVerdict.LOW_LOAD -> R.string.verdict_low_load_detail
        }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.manifold_verdict_header),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(detailRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSaveTicket,
                    modifier = Modifier.weight(1f).testTag("btn_log_reading"),
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.manifold_save_ticket),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                FilledTonalButton(
                    onClick = onOpenAiScan,
                    modifier = Modifier.weight(1f).testTag("btn_ai_scan"),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.manifold_ai_scan),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            OutlinedButton(
                onClick = onToggleRooftopHud,
                modifier = Modifier.fillMaxWidth().testTag("btn_pin_rooftop"),
            ) {
                Icon(
                    imageVector =
                        if (isRooftopPinned) {
                            Icons.Default.NotificationsOff
                        } else {
                            Icons.Default.NotificationsActive
                        },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text =
                        stringResource(
                            if (isRooftopPinned) {
                                R.string.manifold_unpin_rooftop
                            } else {
                                R.string.manifold_pin_rooftop
                            },
                        ),
                )
            }
        }
    }
}
