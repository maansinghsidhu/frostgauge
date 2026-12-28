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
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.frostgauge.BuildConfig
import com.northfield.frostgauge.R
import com.northfield.frostgauge.data.AppTier
import com.northfield.frostgauge.domain.UnitSystem
import com.northfield.frostgauge.ui.FrostGaugeUiState
import com.northfield.frostgauge.ui.theme.tabular

@Composable
fun SettingsScreen(
    state: FrostGaugeUiState,
    onSetUnitSystem: (UnitSystem) -> Unit,
    onElevationChange: (Int) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleTestProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onRestorePurchases: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProStatusCard(
            tier = state.tier,
            onOpenPaywall = onOpenPaywall,
            onRestorePurchases = onRestorePurchases,
        )

        UnitsAndElevationCard(
            unitSystem = state.settings.unitSystem,
            elevationFt = state.settings.elevationFt,
            onSetUnitSystem = onSetUnitSystem,
            onElevationChange = onElevationChange,
        )

        AppearanceAndQaCard(
            dynamicColor = state.settings.dynamicColorEnabled,
            testProPreview = state.settings.testProPreviewEnabled,
            onToggleDynamicColor = onToggleDynamicColor,
            onToggleTestProPreview = onToggleTestProPreview,
        )

        CloudBackupCard(
            state = state,
            onGoogleSignIn = onGoogleSignIn,
            onSignOut = onSignOut,
            onSyncNow = onSyncNow,
        )

        OutlinedButton(
            onClick = onOpenPrivacyPolicy,
            modifier = Modifier.fillMaxWidth().testTag("btn_privacy_policy"),
        ) {
            Icon(Icons.Default.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(stringResource(R.string.settings_privacy_policy))
        }

        Text(
            text = stringResource(R.string.settings_version_label, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ProStatusCard(
    tier: AppTier,
    onOpenPaywall: () -> Unit,
    onRestorePurchases: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null)
                Text(
                    text =
                        stringResource(
                            if (tier == AppTier.PRO) R.string.pro_active_status else R.string.pro_free_status,
                        ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("txt_tier_status"),
                )
            }
            Text(
                text = stringResource(R.string.pro_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenPaywall,
                    modifier = Modifier.weight(1f).testTag("btn_upgrade_pro"),
                ) {
                    Text(stringResource(R.string.action_upgrade_pro))
                }
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.weight(1f).testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.pro_restore_purchases))
                }
            }
        }
    }
}

@Composable
private fun UnitsAndElevationCard(
    unitSystem: UnitSystem,
    elevationFt: Int,
    onSetUnitSystem: (UnitSystem) -> Unit,
    onElevationChange: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_units_header),
                style = MaterialTheme.typography.titleSmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = unitSystem == UnitSystem.IMPERIAL,
                    onClick = { onSetUnitSystem(UnitSystem.IMPERIAL) },
                    label = { Text(stringResource(R.string.settings_unit_imperial)) },
                    modifier = Modifier.testTag("btn_unit_imperial"),
                )
                FilterChip(
                    selected = unitSystem == UnitSystem.METRIC,
                    onClick = { onSetUnitSystem(UnitSystem.METRIC) },
                    label = { Text(stringResource(R.string.settings_unit_metric)) },
                    modifier = Modifier.testTag("btn_unit_metric"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.settings_elevation_label),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = { onElevationChange((elevationFt - 500).coerceAtLeast(0)) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = null)
                    }
                    Text(
                        text = "$elevationFt ft",
                        style = MaterialTheme.typography.labelLarge.tabular(),
                    )
                    FilledTonalIconButton(
                        onClick = { onElevationChange((elevationFt + 500).coerceAtMost(14_000)) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceAndQaCard(
    dynamicColor: Boolean,
    testProPreview: Boolean,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleTestProPreview: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_appearance_header),
                style = MaterialTheme.typography.titleSmall,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_dynamic_color), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        stringResource(R.string.settings_dynamic_color_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = dynamicColor,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }
            if (BuildConfig.DEBUG) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_test_pro_preview),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            stringResource(R.string.settings_test_pro_preview_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = testProPreview,
                        onCheckedChange = onToggleTestProPreview,
                        modifier = Modifier.testTag("switch_test_pro_preview"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CloudBackupCard(
    state: FrostGaugeUiState,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_cloud_header),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(R.string.settings_sync_offline_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.auth.uid != null) {
                Text(
                    text = state.auth.email ?: state.auth.displayName.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onSyncNow,
                        enabled = !state.auth.isSyncing,
                        modifier = Modifier.weight(1f).testTag("btn_sync_now"),
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(stringResource(R.string.settings_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("btn_sign_out"),
                    ) {
                        Text(stringResource(R.string.settings_sign_out))
                    }
                }
            } else {
                FilledTonalButton(
                    onClick = onGoogleSignIn,
                    modifier = Modifier.fillMaxWidth().testTag("btn_google_signin"),
                ) {
                    Text(stringResource(R.string.settings_sign_in_google))
                }
                state.auth.errorMessage?.let { errMsg ->
                    Text(
                        text = errMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("txt_auth_error"),
                    )
                }
            }
        }
    }
}
