@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.frostgauge.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.frostgauge.R
import com.northfield.frostgauge.data.BillingUiState
import com.northfield.frostgauge.data.NameplateScanResult
import com.northfield.frostgauge.data.local.RackAssetEntity
import com.northfield.frostgauge.domain.MeteringType
import com.northfield.frostgauge.domain.RefrigerantCatalog
import com.northfield.frostgauge.ui.AiScanState
import com.northfield.frostgauge.ui.theme.tabular
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefrigerantPickerSheet(
    selectedId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .testTag("sheet_refrigerant_picker")
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.manifold_change_refrigerant),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(RefrigerantCatalog.all, key = { it.id }) { spec ->
                    val isCurrent = spec.id == selectedId
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color =
                            if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelect(spec.id)
                                    onDismiss()
                                }
                                .testTag("pick_ref_${spec.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${spec.code} · ${spec.safetyClass.label}",
                                    style = MaterialTheme.typography.titleSmall.tabular(),
                                )
                                Text(
                                    text = spec.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isCurrent) {
                                Icon(Icons.Default.Check, contentDescription = null)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SaveTicketDialog(
    onSave: (customerName: String, unitTag: String, notes: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var customer by rememberSaveable { mutableStateOf("") }
    var unitTag by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.tickets_save_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .semantics { testTagsAsResourceId = true }
                        .testTag("dialog_save_ticket"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = customer,
                    onValueChange = { customer = it },
                    label = { Text(stringResource(R.string.tickets_customer_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_customer_name"),
                )
                OutlinedTextField(
                    value = unitTag,
                    onValueChange = { unitTag = it },
                    label = { Text(stringResource(R.string.tickets_unit_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_unit_tag"),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.tickets_notes_label)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("input_ticket_notes"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(customer, unitTag, notes)
                    onDismiss()
                },
                modifier =
                    Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_save_ticket"),
            ) {
                Text(stringResource(R.string.tickets_save_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.tickets_cancel_action))
            }
        },
    )
}

@Composable
fun AddAssetDialog(
    defaultRefrigerantId: String,
    onSave: (RackAssetEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    var site by rememberSaveable { mutableStateOf("") }
    var unitTag by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.assets_add_cta),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = site,
                    onValueChange = { site = it },
                    label = { Text(stringResource(R.string.tickets_customer_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_asset_site"),
                )
                OutlinedTextField(
                    value = unitTag,
                    onValueChange = { unitTag = it },
                    label = { Text(stringResource(R.string.tickets_unit_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_asset_unit"),
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text(stringResource(R.string.tickets_notes_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_asset_notes"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val spec = RefrigerantCatalog.findById(defaultRefrigerantId)
                    onSave(
                        RackAssetEntity(
                            id = UUID.randomUUID().toString(),
                            siteName = site.trim().ifBlank { "Commercial Rooftop" },
                            unitTag = unitTag.trim().ifBlank { "RTU-1" },
                            manufacturer = "Field Unit",
                            modelNumber = model.trim().ifBlank { "A2L-36" },
                            refrigerantId = spec.id,
                            meteringType = MeteringType.TXV.name,
                            targetSubcoolingF = spec.defaultTargetSubcoolingF,
                            factoryChargeOz = 96.0,
                            notes = model.trim(),
                            updatedAtEpochMs = System.currentTimeMillis(),
                        ),
                    )
                    onDismiss()
                },
                modifier =
                    Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_save_asset"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.tickets_cancel_action))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiNameplateSheet(
    aiState: AiScanState,
    onPickPhoto: () -> Unit,
    onRunDemoSample: () -> Unit,
    onApplyResult: (NameplateScanResult) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .testTag("sheet_ai_scanner")
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_pro_badge),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.ai_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.ai_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPickPhoto,
                    modifier = Modifier.weight(1f).testTag("btn_ai_pick_photo"),
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(stringResource(R.string.ai_pick_photo))
                }
                FilledTonalButton(
                    onClick = onRunDemoSample,
                    modifier = Modifier.weight(1f).testTag("btn_ai_demo_scan"),
                ) {
                    Text(stringResource(R.string.ai_demo_sample))
                }
            }
            if (aiState.isScanning) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.ai_analyzing))
                }
            }
            aiState.result?.let { result ->
                AiScanResultCard(
                    result = result,
                    onApply = {
                        onApplyResult(result)
                        onDismiss()
                    },
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AiScanResultCard(
    result: NameplateScanResult,
    onApply: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "${result.manufacturer} · ${result.modelNumber}",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text =
                    "${result.refrigerantCode} · " +
                        "Target SC ${result.targetSubcoolingF}°F · " +
                        "Charge ${result.factoryChargeOz} oz",
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = result.faultCode, style = MaterialTheme.typography.labelMedium)
            Text(text = result.repairNote, style = MaterialTheme.typography.bodySmall)
            if (result.isOfflinePreview) {
                Text(
                    text = stringResource(R.string.ai_offline_preview_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onApply,
                modifier = Modifier.fillMaxWidth().testTag("btn_ai_apply"),
            ) {
                Text(stringResource(R.string.ai_apply_to_manifold))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallSheet(
    billing: BillingUiState,
    onSelectPlan: (String) -> Unit,
    onRestore: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .testTag("sheet_paywall")
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.pro_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(stringResource(R.string.pro_subtitle), style = MaterialTheme.typography.bodyMedium)
            Text("• ${stringResource(R.string.pro_feature_ai)}", style = MaterialTheme.typography.bodySmall)
            Text("• ${stringResource(R.string.pro_feature_pdf)}", style = MaterialTheme.typography.bodySmall)
            Text("• ${stringResource(R.string.pro_feature_sync)}", style = MaterialTheme.typography.bodySmall)
            Text("• ${stringResource(R.string.pro_feature_assets)}", style = MaterialTheme.typography.bodySmall)

            Button(
                onClick = { onSelectPlan(BillingUiState.PRODUCT_YEARLY) },
                modifier = Modifier.fillMaxWidth().testTag("btn_plan_yearly"),
            ) {
                Text("${stringResource(R.string.pro_plan_yearly)} (${stringResource(R.string.pro_plan_yearly_badge)})")
            }
            FilledTonalButton(
                onClick = { onSelectPlan(BillingUiState.PRODUCT_MONTHLY) },
                modifier = Modifier.fillMaxWidth().testTag("btn_plan_monthly"),
            ) {
                Text(stringResource(R.string.pro_plan_monthly))
            }
            OutlinedButton(
                onClick = { onSelectPlan(BillingUiState.PRODUCT_LIFETIME) },
                modifier = Modifier.fillMaxWidth().testTag("btn_plan_lifetime"),
            ) {
                Text(stringResource(R.string.pro_plan_lifetime))
            }
            TextButton(
                onClick = onRestore,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(stringResource(R.string.pro_restore_purchases))
            }
            if (billing.isPendingPurchase) {
                Text(
                    text = stringResource(R.string.pro_billing_pending),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            billing.statusMessage?.let {
                Text(
                    text = stringResource(R.string.pro_billing_unavailable),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
