@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.frostgauge.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.frostgauge.R
import com.northfield.frostgauge.data.AppTier
import com.northfield.frostgauge.data.local.RackAssetEntity
import com.northfield.frostgauge.data.local.ServiceTicketEntity
import com.northfield.frostgauge.domain.UnitSystem
import com.northfield.frostgauge.ui.FrostGaugeUiState
import com.northfield.frostgauge.ui.UnitFormatter
import com.northfield.frostgauge.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TicketsScreen(
    state: FrostGaugeUiState,
    onNavigateToManifold: () -> Unit,
    onDeleteTicket: (String) -> Unit,
    onDeleteAsset: (String) -> Unit,
    onLoadAsset: (RackAssetEntity) -> Unit,
    onExportCsv: () -> Unit,
    onExportText: () -> Unit,
    onExportPdf: () -> Unit,
    onImportJson: () -> Unit,
    onOpenAddAsset: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var pendingDeleteTicketId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingDeleteTicket = state.tickets.firstOrNull { it.id == pendingDeleteTicketId }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("tab_logs"),
            ) {
                Text(stringResource(R.string.tickets_tab_logs))
            }
            SegmentedButton(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("tab_assets"),
            ) {
                Text(stringResource(R.string.tickets_tab_assets))
            }
        }

        if (selectedSubTab == 0) {
            LogsTabBody(
                state = state,
                onNavigateToManifold = onNavigateToManifold,
                onRequestDelete = { pendingDeleteTicketId = it.id },
                onExportCsv = onExportCsv,
                onExportText = onExportText,
                onExportPdf = { if (state.tier == AppTier.PRO) onExportPdf() else onOpenPaywall() },
                onImportJson = onImportJson,
            )
        } else {
            AssetsTabBody(
                assets = state.assets,
                onOpenAddAsset = onOpenAddAsset,
                onLoadAsset = onLoadAsset,
                onDeleteAsset = onDeleteAsset,
            )
        }
    }

    pendingDeleteTicket?.let { ticket ->
        DeleteTicketConfirmDialog(
            ticket = ticket,
            onConfirm = {
                onDeleteTicket(ticket.id)
                pendingDeleteTicketId = null
            },
            onDismiss = { pendingDeleteTicketId = null },
        )
    }
}

@Composable
private fun ColumnScope.LogsTabBody(
    state: FrostGaugeUiState,
    onNavigateToManifold: () -> Unit,
    onRequestDelete: (ServiceTicketEntity) -> Unit,
    onExportCsv: () -> Unit,
    onExportText: () -> Unit,
    onExportPdf: () -> Unit,
    onImportJson: () -> Unit,
) {
    ExportActionBar(
        onExportCsv = onExportCsv,
        onExportText = onExportText,
        onExportPdf = onExportPdf,
        onImportJson = onImportJson,
    )
    if (state.tickets.isEmpty()) {
        EmptyStateCard(
            title = stringResource(R.string.tickets_empty_title),
            body = stringResource(R.string.tickets_empty_body),
            ctaLabel = stringResource(R.string.tickets_empty_cta),
            onCta = onNavigateToManifold,
        )
    } else {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.tickets, key = { it.id }) { ticket ->
                TicketCard(
                    ticket = ticket,
                    unitSystem = state.settings.unitSystem,
                    onDelete = { onRequestDelete(ticket) },
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.AssetsTabBody(
    assets: List<RackAssetEntity>,
    onOpenAddAsset: () -> Unit,
    onLoadAsset: (RackAssetEntity) -> Unit,
    onDeleteAsset: (String) -> Unit,
) {
    FilledTonalButton(
        onClick = onOpenAddAsset,
        modifier = Modifier.fillMaxWidth().testTag("btn_add_asset"),
    ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(stringResource(R.string.assets_add_cta))
    }
    if (assets.isEmpty()) {
        EmptyStateCard(
            title = stringResource(R.string.assets_empty_title),
            body = stringResource(R.string.assets_empty_body),
            ctaLabel = stringResource(R.string.assets_add_cta),
            onCta = onOpenAddAsset,
        )
    } else {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(assets, key = { it.id }) { asset ->
                AssetCard(
                    asset = asset,
                    onLoad = { onLoadAsset(asset) },
                    onDelete = { onDeleteAsset(asset.id) },
                )
            }
        }
    }
}

@Composable
private fun DeleteTicketConfirmDialog(
    ticket: ServiceTicketEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.tickets_delete_confirm_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Text(
                text = stringResource(R.string.tickets_delete_confirm_body, ticket.customerName),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier =
                    Modifier
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_delete_ticket"),
            ) {
                Text(stringResource(R.string.tickets_delete_action))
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
private fun ExportActionBar(
    onExportCsv: () -> Unit,
    onExportText: () -> Unit,
    onExportPdf: () -> Unit,
    onImportJson: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = onExportCsv,
                modifier = Modifier.weight(1f).testTag("btn_export_csv"),
            ) {
                Icon(Icons.Default.TableView, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(stringResource(R.string.tickets_export_csv), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            FilledTonalButton(
                onClick = onExportText,
                modifier = Modifier.weight(1f).testTag("btn_export_text"),
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(stringResource(R.string.tickets_export_text), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onExportPdf,
                modifier = Modifier.weight(1f).testTag("btn_export_pdf"),
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(stringResource(R.string.tickets_export_pdf), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onImportJson,
                modifier = Modifier.weight(1f).testTag("btn_import_json"),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(stringResource(R.string.tickets_import_json), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun EmptyStateCard(
    title: String,
    body: String,
    ctaLabel: String,
    onCta: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onCta) { Text(ctaLabel) }
        }
    }
}

@Composable
private fun TicketCard(
    ticket: ServiceTicketEntity,
    unitSystem: UnitSystem,
    onDelete: () -> Unit,
) {
    val timestamp =
        remember(ticket.createdAtEpochMs) {
            SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(ticket.createdAtEpochMs))
        }
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("ticket_card_${ticket.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${ticket.customerName} · ${ticket.unitTag}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        "${ticket.refrigerantCode} · " +
                            "${UnitFormatter.pressure(ticket.suctionPsig, unitSystem)} / " +
                            UnitFormatter.pressure(ticket.liquidPsig, unitSystem),
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text =
                        "SH ${UnitFormatter.deltaTemp(ticket.superheatF, unitSystem)} · " +
                            "SC ${UnitFormatter.deltaTemp(ticket.subcoolingF, unitSystem)} · " +
                            "${ticket.verdict} · $timestamp",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (ticket.notes.isNotBlank()) {
                    Text(
                        text = ticket.notes,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp).testTag("btn_delete_ticket_${ticket.id}"),
            ) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.tickets_delete_action))
            }
        }
    }
}

@Composable
private fun AssetCard(
    asset: RackAssetEntity,
    onLoad: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${asset.siteName} · ${asset.unitTag}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${asset.manufacturer} ${asset.modelNumber} · ${asset.refrigerantId.uppercase(Locale.US)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (asset.notes.isNotBlank()) {
                    Text(
                        text = asset.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            FilledTonalButton(onClick = onLoad) { Text(stringResource(R.string.pt_load_into_manifold)) }
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.tickets_delete_action))
            }
        }
    }
}
