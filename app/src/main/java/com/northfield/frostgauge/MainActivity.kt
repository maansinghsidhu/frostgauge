@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.frostgauge

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.frostgauge.data.AppTier
import com.northfield.frostgauge.ui.ConsoleTab
import com.northfield.frostgauge.ui.FrostGaugeUiState
import com.northfield.frostgauge.ui.FrostGaugeViewModel
import com.northfield.frostgauge.ui.screens.AddAssetDialog
import com.northfield.frostgauge.ui.screens.AiNameplateSheet
import com.northfield.frostgauge.ui.screens.ManifoldScreen
import com.northfield.frostgauge.ui.screens.PaywallSheet
import com.northfield.frostgauge.ui.screens.PtChartScreen
import com.northfield.frostgauge.ui.screens.RefrigerantPickerSheet
import com.northfield.frostgauge.ui.screens.SaveTicketDialog
import com.northfield.frostgauge.ui.screens.SettingsScreen
import com.northfield.frostgauge.ui.screens.TicketsScreen
import com.northfield.frostgauge.ui.theme.FrostGaugeTheme
import com.northfield.frostgauge.ui.theme.tabular
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val PRIVACY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge"

class MainActivity : ComponentActivity() {
    private val viewModel: FrostGaugeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialTab = resolveInitialTab(intent)
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            FrostGaugeTheme(dynamicColor = state.settings.dynamicColorEnabled) {
                FrostGaugeRoot(
                    activity = this,
                    viewModel = viewModel,
                    state = state,
                    initialTab = initialTab,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.account.refreshBillingOnResume()
    }

    private fun resolveInitialTab(intent: Intent?): ConsoleTab {
        return when (intent?.getStringExtra("route")) {
            "pt_chart" -> ConsoleTab.PT_CHART
            "tickets" -> ConsoleTab.TICKETS
            "settings" -> ConsoleTab.SETTINGS
            else -> ConsoleTab.MANIFOLD
        }
    }
}

private class ModalFlagHolder(
    private val pickerState: MutableState<Boolean>,
    private val saveTicketState: MutableState<Boolean>,
    private val addAssetState: MutableState<Boolean>,
    private val aiSheetState: MutableState<Boolean>,
    private val paywallState: MutableState<Boolean>,
) {
    var showRefrigerantPicker by pickerState
    var showSaveTicketDialog by saveTicketState
    var showAddAssetDialog by addAssetState
    var showAiSheet by aiSheetState
    var showPaywallSheet by paywallState
}

@Composable
private fun rememberModalFlags(): ModalFlagHolder {
    val picker = rememberSaveable { mutableStateOf(false) }
    val saveTicket = rememberSaveable { mutableStateOf(false) }
    val addAsset = rememberSaveable { mutableStateOf(false) }
    val aiSheet = rememberSaveable { mutableStateOf(false) }
    val paywall = rememberSaveable { mutableStateOf(false) }
    return remember(picker, saveTicket, addAsset, aiSheet, paywall) {
        ModalFlagHolder(picker, saveTicket, addAsset, aiSheet, paywall)
    }
}

@Composable
fun FrostGaugeRoot(
    activity: ComponentActivity?,
    viewModel: FrostGaugeViewModel,
    state: FrostGaugeUiState,
    initialTab: ConsoleTab = ConsoleTab.MANIFOLD,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }
    var activeTab by rememberSaveable { mutableStateOf(initialTab) }
    val modals = rememberModalFlags()

    val jsonImportLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                viewModel.records.importTicketsFromJsonUri(uri) { res ->
                    scope.launch {
                        val msg =
                            res.fold(
                                onSuccess = { n -> context.getString(R.string.msg_import_success, n) },
                                onFailure = { context.getString(R.string.msg_import_error) },
                            )
                        snackbarHost.showSnackbar(msg)
                    }
                }
            }
        }

    Box(modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHost) },
            topBar = {
                InstrumentTopDeck(
                    state = state,
                    onPickRefrigerant = { modals.showRefrigerantPicker = true },
                    onToggleUnits = { viewModel.toggleUnitSystem() },
                )
            },
            bottomBar = { ConsoleBottomBar(activeTab = activeTab, onSelectTab = { activeTab = it }) },
        ) { innerPadding ->
            ConsoleTabContent(
                activeTab = activeTab,
                state = state,
                activity = activity,
                viewModel = viewModel,
                snackbarHost = snackbarHost,
                scope = scope,
                modals = modals,
                onSelectTab = { activeTab = it },
                onImportJson = { jsonImportLauncher.launch(arrayOf("application/json", "text/plain")) },
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            )
        }
    }

    FrostGaugeModals(
        activity = activity,
        viewModel = viewModel,
        state = state,
        modals = modals,
        snackbarHost = snackbarHost,
        scope = scope,
    )
}

@Composable
private fun ConsoleTabContent(
    activeTab: ConsoleTab,
    state: FrostGaugeUiState,
    activity: ComponentActivity?,
    viewModel: FrostGaugeViewModel,
    snackbarHost: SnackbarHostState,
    scope: CoroutineScope,
    modals: ModalFlagHolder,
    onSelectTab: (ConsoleTab) -> Unit,
    onImportJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Box(modifier = modifier) {
        when (activeTab) {
            ConsoleTab.MANIFOLD ->
                ManifoldTabRoute(
                    state = state,
                    viewModel = viewModel,
                    modals = modals,
                    snackbarHost = snackbarHost,
                    scope = scope,
                )

            ConsoleTab.PT_CHART ->
                PtChartScreen(
                    state = state,
                    onSelectRefrigerant = { viewModel.selectRefrigerant(it) },
                    onToggleFavorite = { viewModel.account.toggleFavoriteRefrigerant(it) },
                    onPinWidget = { viewModel.account.pinRefrigerantToWidget(it) },
                    onLoadInManifold = { onSelectTab(ConsoleTab.MANIFOLD) },
                )

            ConsoleTab.TICKETS ->
                TicketsTabRoute(
                    state = state,
                    viewModel = viewModel,
                    modals = modals,
                    snackbarHost = snackbarHost,
                    scope = scope,
                    onSelectTab = onSelectTab,
                    onImportJson = onImportJson,
                )

            ConsoleTab.SETTINGS ->
                SettingsScreen(
                    state = state,
                    onSetUnitSystem = { viewModel.setUnitSystem(it) },
                    onElevationChange = { viewModel.updateElevationFt(it) },
                    onToggleDynamicColor = { viewModel.account.setDynamicColorEnabled(it) },
                    onToggleTestProPreview = { viewModel.account.setTestProPreviewEnabled(it) },
                    onOpenPaywall = { modals.showPaywallSheet = true },
                    onRestorePurchases = { viewModel.account.restorePurchases() },
                    onGoogleSignIn = { activity?.let { viewModel.account.signInWithGoogle(it) } },
                    onSignOut = { viewModel.account.signOut() },
                    onSyncNow = {
                        viewModel.account.syncCloudNow { res ->
                            scope.launch {
                                val msg =
                                    res.fold(
                                        onSuccess = { n -> context.getString(R.string.msg_sync_complete, n) },
                                        onFailure = { context.getString(R.string.msg_sync_requires_signin) },
                                    )
                                snackbarHost.showSnackbar(msg)
                            }
                        }
                    },
                    onOpenPrivacyPolicy = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))) }
                    },
                )
        }
    }
}

@Composable
private fun ManifoldTabRoute(
    state: FrostGaugeUiState,
    viewModel: FrostGaugeViewModel,
    modals: ModalFlagHolder,
    snackbarHost: SnackbarHostState,
    scope: CoroutineScope,
) {
    val context = LocalContext.current
    ManifoldScreen(
        state = state,
        onSuctionPsigChange = { p -> viewModel.updateManifold { s, _ -> s.copy(suctionPsig = p) } },
        onLiquidPsigChange = { p -> viewModel.updateManifold { s, _ -> s.copy(liquidPsig = p) } },
        onSuctionTempChange = { t -> viewModel.updateManifold { s, _ -> s.copy(suctionLineTempF = t) } },
        onLiquidTempChange = { t -> viewModel.updateManifold { s, _ -> s.copy(liquidLineTempF = t) } },
        onMeteringChange = { m -> viewModel.updateManifold { s, _ -> s.copy(meteringType = m) } },
        onTargetScChange = { sc -> viewModel.updateManifold { s, _ -> s.copy(targetSubcoolingF = sc) } },
        onIndoorWbChange = { wb -> viewModel.updateManifold { s, _ -> s.copy(indoorWetBulbF = wb) } },
        onOutdoorDbChange = { db -> viewModel.updateManifold { s, _ -> s.copy(outdoorDryBulbF = db) } },
        onOpenSaveTicket = { modals.showSaveTicketDialog = true },
        onOpenAiScan = {
            if (state.tier == AppTier.PRO) modals.showAiSheet = true else modals.showPaywallSheet = true
        },
        onToggleRooftopHud = {
            if (!viewModel.toggleRooftopHud()) {
                scope.launch { snackbarHost.showSnackbar(context.getString(R.string.notif_permission_hint)) }
            }
        },
    )
}

@Composable
private fun TicketsTabRoute(
    state: FrostGaugeUiState,
    viewModel: FrostGaugeViewModel,
    modals: ModalFlagHolder,
    snackbarHost: SnackbarHostState,
    scope: CoroutineScope,
    onSelectTab: (ConsoleTab) -> Unit,
    onImportJson: () -> Unit,
) {
    val context = LocalContext.current
    TicketsScreen(
        state = state,
        onNavigateToManifold = { onSelectTab(ConsoleTab.MANIFOLD) },
        onDeleteTicket = { viewModel.records.deleteTicket(it) },
        onDeleteAsset = { viewModel.records.deleteAsset(it) },
        onLoadAsset = {
            viewModel.loadAssetIntoManifold(it)
            onSelectTab(ConsoleTab.MANIFOLD)
        },
        onExportCsv = {
            shareTextPayload(context, viewModel.records.exportCsv(), "text/csv")
            scope.launch { snackbarHost.showSnackbar(context.getString(R.string.msg_export_ready)) }
        },
        onExportText = {
            shareTextPayload(context, viewModel.records.exportPlainText(), "text/plain")
            scope.launch { snackbarHost.showSnackbar(context.getString(R.string.msg_export_ready)) }
        },
        onExportPdf = {
            scope.launch {
                sharePdfFile(context, viewModel.records.generateLatestPdfReport())
                snackbarHost.showSnackbar(context.getString(R.string.msg_export_ready))
            }
        },
        onImportJson = onImportJson,
        onOpenAddAsset = { modals.showAddAssetDialog = true },
        onOpenPaywall = { modals.showPaywallSheet = true },
    )
}

@Composable
private fun FrostGaugeModals(
    activity: ComponentActivity?,
    viewModel: FrostGaugeViewModel,
    state: FrostGaugeUiState,
    modals: ModalFlagHolder,
    snackbarHost: SnackbarHostState,
    scope: CoroutineScope,
) {
    val context = LocalContext.current
    val photoPickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) viewModel.runAiNameplateScan(uri)
        }

    if (modals.showRefrigerantPicker) {
        RefrigerantPickerSheet(
            selectedId = state.activeRefrigerant.id,
            onSelect = { viewModel.selectRefrigerant(it) },
            onDismiss = { modals.showRefrigerantPicker = false },
        )
    }
    if (modals.showSaveTicketDialog) {
        SaveTicketDialog(
            onSave = { customer, unitTag, notes ->
                viewModel.records.saveTicket(customer, unitTag, notes)
                scope.launch { snackbarHost.showSnackbar(context.getString(R.string.msg_ticket_saved)) }
            },
            onDismiss = { modals.showSaveTicketDialog = false },
        )
    }
    if (modals.showAddAssetDialog) {
        AddAssetDialog(
            defaultRefrigerantId = state.activeRefrigerant.id,
            onSave = { asset ->
                viewModel.records.saveAsset(asset)
                scope.launch { snackbarHost.showSnackbar(context.getString(R.string.msg_asset_saved)) }
            },
            onDismiss = { modals.showAddAssetDialog = false },
        )
    }
    if (modals.showAiSheet) {
        AiNameplateSheet(
            aiState = state.aiScan,
            onPickPhoto = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onRunDemoSample = { viewModel.runAiNameplateScan(null) },
            onApplyResult = { result -> viewModel.applyAiResultToManifold(result) },
            onDismiss = { modals.showAiSheet = false },
        )
    }
    if (modals.showPaywallSheet) {
        PaywallSheet(
            billing = state.billing,
            onSelectPlan = { productId -> activity?.let { viewModel.account.launchBilling(it, productId) } },
            onRestore = { viewModel.account.restorePurchases() },
            onDismiss = { modals.showPaywallSheet = false },
        )
    }
}

@Composable
private fun InstrumentTopDeck(
    state: FrostGaugeUiState,
    onPickRefrigerant: () -> Unit,
    onToggleUnits: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onPickRefrigerant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_select_refrigerant"),
                ) {
                    Text(
                        text = "${state.activeRefrigerant.code} · ${state.activeRefrigerant.safetyClass.label}",
                        style = MaterialTheme.typography.labelLarge.tabular(),
                    )
                }
                IconButton(
                    onClick = onToggleUnits,
                    modifier = Modifier.size(48.dp).testTag("btn_toggle_units"),
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = stringResource(R.string.manifold_toggle_units),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsoleBottomBar(
    activeTab: ConsoleTab,
    onSelectTab: (ConsoleTab) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = activeTab == ConsoleTab.MANIFOLD,
            onClick = { onSelectTab(ConsoleTab.MANIFOLD) },
            icon = { Icon(Icons.Default.Speed, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_manifold)) },
            modifier = Modifier.testTag("tab_manifold"),
        )
        NavigationBarItem(
            selected = activeTab == ConsoleTab.PT_CHART,
            onClick = { onSelectTab(ConsoleTab.PT_CHART) },
            icon = { Icon(Icons.Default.TableChart, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_pt_chart)) },
            modifier = Modifier.testTag("tab_pt_chart"),
        )
        NavigationBarItem(
            selected = activeTab == ConsoleTab.TICKETS,
            onClick = { onSelectTab(ConsoleTab.TICKETS) },
            icon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_tickets)) },
            modifier = Modifier.testTag("tab_tickets"),
        )
        NavigationBarItem(
            selected = activeTab == ConsoleTab.SETTINGS,
            onClick = { onSelectTab(ConsoleTab.SETTINGS) },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_settings)) },
            modifier = Modifier.testTag("tab_settings"),
        )
    }
}

private fun shareTextPayload(
    context: Context,
    content: String,
    mimeType: String,
) {
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_TEXT, content)
        }
    runCatching {
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.msg_export_ready)))
    }
}

private fun sharePdfFile(
    context: Context,
    file: File,
) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    runCatching {
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.msg_export_ready)))
    }
}
