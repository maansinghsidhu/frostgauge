package com.northfield.frostgauge.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.frostgauge.FrostGaugeApplication
import com.northfield.frostgauge.data.AppTier
import com.northfield.frostgauge.data.BillingUiState
import com.northfield.frostgauge.data.CloudAuthState
import com.northfield.frostgauge.data.NameplateScanResult
import com.northfield.frostgauge.data.UserSettings
import com.northfield.frostgauge.data.local.RackAssetEntity
import com.northfield.frostgauge.data.local.ServiceTicketEntity
import com.northfield.frostgauge.domain.ChargeDiagnosis
import com.northfield.frostgauge.domain.CsvSanitizer
import com.northfield.frostgauge.domain.ExportTicketPayload
import com.northfield.frostgauge.domain.MeteringType
import com.northfield.frostgauge.domain.PdfInspectionReportGenerator
import com.northfield.frostgauge.domain.PlainTextTicketFormatter
import com.northfield.frostgauge.domain.PtEngine
import com.northfield.frostgauge.domain.PtRow
import com.northfield.frostgauge.domain.RefrigerantCatalog
import com.northfield.frostgauge.domain.RefrigerantSpec
import com.northfield.frostgauge.domain.TicketJsonSerializer
import com.northfield.frostgauge.domain.UnitSystem
import com.northfield.frostgauge.widget.FrostGaugeWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class ConsoleTab {
    MANIFOLD,
    PT_CHART,
    TICKETS,
    SETTINGS,
}

data class AiScanState(
    val isScanning: Boolean = false,
    val result: NameplateScanResult? = null,
)

data class FrostGaugeUiState(
    val settings: UserSettings = UserSettings(),
    val activeRefrigerant: RefrigerantSpec = RefrigerantCatalog.all.first(),
    val diagnosis: ChargeDiagnosis =
        PtEngine.diagnose(
            spec = RefrigerantCatalog.all.first(),
            suctionPsig = 112.0,
            liquidPsig = 325.0,
            suctionLineTempF = 53.0,
            liquidLineTempF = 94.0,
            meteringType = MeteringType.TXV,
            targetSubcoolingF = 10.0,
            indoorWetBulbF = 65.0,
            outdoorDryBulbF = 85.0,
            elevationFt = 0,
        ),
    val ptRows: List<PtRow> = PtEngine.generatePtTable(RefrigerantCatalog.all.first()),
    val tickets: List<ServiceTicketEntity> = emptyList(),
    val assets: List<RackAssetEntity> = emptyList(),
    val billing: BillingUiState = BillingUiState(),
    val auth: CloudAuthState = CloudAuthState(),
    val tier: AppTier = AppTier.FREE,
    val aiScan: AiScanState = AiScanState(),
    val isRooftopHudPinned: Boolean = false,
)

private data class LocalAuxiliaryState(
    val aiScan: AiScanState = AiScanState(),
    val isRooftopHudPinned: Boolean = false,
)

class FrostGaugeViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as FrostGaugeApplication
    private val settingsRepo = app.settingsRepository
    private val ticketDao = app.database.serviceTicketDao()
    private val assetDao = app.database.rackAssetDao()
    private val billingRepo = app.billingRepository
    private val aiInterpreter = app.nameplateAiInterpreter
    private val cloudSync = app.cloudSyncRepository
    private val notificationManager = app.serviceNotificationManager

    private val auxState = MutableStateFlow(LocalAuxiliaryState())

    val uiState: StateFlow<FrostGaugeUiState> =
        combine(
            settingsRepo.settingsFlow,
            ticketDao.observeAll(),
            assetDao.observeAll(),
            billingRepo.state,
            cloudSync.authState,
            auxState,
        ) { values ->
            val settings = values[0] as UserSettings
            @Suppress("UNCHECKED_CAST")
            val tickets = values[1] as List<ServiceTicketEntity>
            @Suppress("UNCHECKED_CAST")
            val assets = values[2] as List<RackAssetEntity>
            val billing = values[3] as BillingUiState
            val auth = values[4] as CloudAuthState
            val aux = values[5] as LocalAuxiliaryState
            val spec = RefrigerantCatalog.findById(settings.selectedRefrigerantId)
            val diagnosis =
                PtEngine.diagnose(
                    spec = spec,
                    suctionPsig = settings.suctionPsig,
                    liquidPsig = settings.liquidPsig,
                    suctionLineTempF = settings.suctionLineTempF,
                    liquidLineTempF = settings.liquidLineTempF,
                    meteringType = settings.meteringType,
                    targetSubcoolingF = settings.targetSubcoolingF,
                    indoorWetBulbF = settings.indoorWetBulbF,
                    outdoorDryBulbF = settings.outdoorDryBulbF,
                    elevationFt = settings.elevationFt,
                )
            val tier = if (billing.hasPlayPro || settings.testProPreviewEnabled) AppTier.PRO else AppTier.FREE
            FrostGaugeUiState(
                settings = settings,
                activeRefrigerant = spec,
                diagnosis = diagnosis,
                ptRows = PtEngine.generatePtTable(spec, elevationFt = settings.elevationFt),
                tickets = tickets,
                assets = assets,
                billing = billing,
                auth = auth,
                tier = tier,
                aiScan = aux.aiScan,
                isRooftopHudPinned = aux.isRooftopHudPinned,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FrostGaugeUiState(),
        )

    fun refreshBillingOnResume() = billingRepo.connectAndRefresh()

    fun selectRefrigerant(id: String) {
        val spec = RefrigerantCatalog.findById(id)
        val current = uiState.value.settings
        val midSuction = PtEngine.saturationPressurePsig(spec.dewCurve, 40.0, current.elevationFt)
        val midLiquid = PtEngine.saturationPressurePsig(spec.bubbleCurve, 105.0, current.elevationFt)
        viewModelScope.launch {
            settingsRepo.updateSelectedRefrigerant(spec.id)
            settingsRepo.saveManifoldReadings(
                suctionPsig = midSuction.coerceIn(-15.0, spec.maxLowSidePsig),
                liquidPsig = midLiquid.coerceIn(0.0, spec.maxHighSidePsig),
                suctionLineTempF = 51.0,
                liquidLineTempF = 105.0 - spec.defaultTargetSubcoolingF,
                meteringType = current.meteringType,
                targetSubcoolingF = spec.defaultTargetSubcoolingF,
                indoorWetBulbF = current.indoorWetBulbF,
                outdoorDryBulbF = current.outdoorDryBulbF,
            )
        }
    }

    fun updateManifold(transform: (UserSettings, RefrigerantSpec) -> UserSettings) {
        val current = uiState.value
        val updated = transform(current.settings, current.activeRefrigerant)
        viewModelScope.launch {
            settingsRepo.saveManifoldReadings(
                suctionPsig = updated.suctionPsig.coerceIn(-25.0, current.activeRefrigerant.maxLowSidePsig),
                liquidPsig = updated.liquidPsig.coerceIn(0.0, current.activeRefrigerant.maxHighSidePsig),
                suctionLineTempF = updated.suctionLineTempF.coerceIn(-40.0, 160.0),
                liquidLineTempF = updated.liquidLineTempF.coerceIn(30.0, 180.0),
                meteringType = updated.meteringType,
                targetSubcoolingF = updated.targetSubcoolingF.coerceIn(2.0, 25.0),
                indoorWetBulbF = updated.indoorWetBulbF.coerceIn(45.0, 80.0),
                outdoorDryBulbF = updated.outdoorDryBulbF.coerceIn(50.0, 125.0),
            )
            if (auxState.value.isRooftopHudPinned) publishRooftopHud()
        }
    }

    fun toggleUnitSystem() {
        val next =
            if (uiState.value.settings.unitSystem == UnitSystem.IMPERIAL) {
                UnitSystem.METRIC
            } else {
                UnitSystem.IMPERIAL
            }
        setUnitSystem(next)
    }

    fun setUnitSystem(system: UnitSystem) {
        viewModelScope.launch {
            settingsRepo.updateUnitSystem(system)
            runCatching { FrostGaugeWidget.refreshAll(app) }
        }
    }

    fun updateElevationFt(elevationFt: Int) {
        viewModelScope.launch {
            settingsRepo.updateElevationFt(elevationFt)
            runCatching { FrostGaugeWidget.refreshAll(app) }
        }
    }

    fun toggleFavoriteRefrigerant(id: String) {
        viewModelScope.launch { settingsRepo.toggleFavoriteRefrigerant(id) }
    }

    fun pinRefrigerantToWidget(id: String) {
        viewModelScope.launch {
            settingsRepo.pinWidgetRefrigerant(id)
            runCatching { FrostGaugeWidget.refreshAll(app) }
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDynamicColorEnabled(enabled) }
    }

    fun setTestProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setTestProPreviewEnabled(enabled) }
    }

    fun saveTicket(
        customerName: String,
        unitTag: String,
        notes: String,
    ) {
        val state = uiState.value
        val entity =
            ServiceTicketEntity(
                id = UUID.randomUUID().toString(),
                customerName = customerName.trim().ifBlank { "Field Site" },
                unitTag = unitTag.trim().ifBlank { "Condenser-1" },
                refrigerantId = state.activeRefrigerant.id,
                refrigerantCode = state.activeRefrigerant.code,
                meteringType = state.settings.meteringType.name,
                suctionPsig = state.settings.suctionPsig,
                liquidPsig = state.settings.liquidPsig,
                suctionLineTempF = state.settings.suctionLineTempF,
                liquidLineTempF = state.settings.liquidLineTempF,
                superheatF = state.diagnosis.superheatF,
                subcoolingF = state.diagnosis.subcoolingF,
                verdict = state.diagnosis.verdict.name,
                notes = notes.trim(),
                createdAtEpochMs = System.currentTimeMillis(),
            )
        viewModelScope.launch(Dispatchers.IO) { ticketDao.upsert(entity) }
    }

    fun deleteTicket(id: String) {
        viewModelScope.launch(Dispatchers.IO) { ticketDao.deleteById(id) }
    }

    fun saveAsset(asset: RackAssetEntity) {
        viewModelScope.launch(Dispatchers.IO) { assetDao.upsert(asset) }
    }

    fun deleteAsset(id: String) {
        viewModelScope.launch(Dispatchers.IO) { assetDao.deleteById(id) }
    }

    fun loadAssetIntoManifold(asset: RackAssetEntity) {
        selectRefrigerant(asset.refrigerantId)
        val metering = runCatching { MeteringType.valueOf(asset.meteringType) }.getOrDefault(MeteringType.TXV)
        updateManifold { s, _ ->
            s.copy(meteringType = metering, targetSubcoolingF = asset.targetSubcoolingF)
        }
    }

    fun runAiNameplateScan(uri: Uri?) {
        viewModelScope.launch {
            auxState.update { it.copy(aiScan = AiScanState(isScanning = true)) }
            val result =
                if (uri != null) {
                    aiInterpreter.interpretImageUri(uri)
                } else {
                    aiInterpreter.offlineFallbackSample()
                }
            auxState.update { it.copy(aiScan = AiScanState(isScanning = false, result = result)) }
        }
    }

    fun applyAiResultToManifold(result: NameplateScanResult) {
        val spec = RefrigerantCatalog.findByCode(result.refrigerantCode) ?: RefrigerantCatalog.all.first()
        selectRefrigerant(spec.id)
        updateManifold { s, _ -> s.copy(targetSubcoolingF = result.targetSubcoolingF) }
        saveAsset(
            RackAssetEntity(
                id = UUID.randomUUID().toString(),
                siteName = result.manufacturer,
                unitTag = result.modelNumber,
                manufacturer = result.manufacturer,
                modelNumber = result.modelNumber,
                refrigerantId = spec.id,
                meteringType = MeteringType.TXV.name,
                targetSubcoolingF = result.targetSubcoolingF,
                factoryChargeOz = result.factoryChargeOz,
                notes = "${result.faultCode}: ${result.repairNote}",
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    fun toggleRooftopHud(): Boolean {
        val currentlyPinned = auxState.value.isRooftopHudPinned
        return if (currentlyPinned) {
            notificationManager.unpinRooftopHud()
            auxState.update { it.copy(isRooftopHudPinned = false) }
            true
        } else {
            val posted = publishRooftopHud()
            auxState.update { it.copy(isRooftopHudPinned = posted) }
            posted
        }
    }

    private fun publishRooftopHud(): Boolean {
        val state = uiState.value
        val unit = state.settings.unitSystem
        return notificationManager.pinRooftopHud(
            refrigerantCode = state.activeRefrigerant.code,
            verdictLabel = state.diagnosis.verdict.name.replace('_', ' '),
            suctionLabel = UnitFormatter.pressure(state.settings.suctionPsig, unit),
            liquidLabel = UnitFormatter.pressure(state.settings.liquidPsig, unit),
            superheatLabel = UnitFormatter.deltaTemp(state.diagnosis.superheatF, unit),
            subcoolingLabel = UnitFormatter.deltaTemp(state.diagnosis.subcoolingF, unit),
        )
    }

    fun exportCsv(): String = CsvSanitizer.exportTicketsCsv(uiState.value.tickets.map { it.toExportPayload() })

    fun exportPlainText(): String {
        val first = uiState.value.tickets.firstOrNull() ?: return buildAdHocPayload().let(
            PlainTextTicketFormatter::formatTicket,
        )
        return PlainTextTicketFormatter.formatTicket(first.toExportPayload())
    }

    suspend fun generateLatestPdfReport(): File =
        withContext(Dispatchers.IO) {
            val payload = uiState.value.tickets.firstOrNull()?.toExportPayload() ?: buildAdHocPayload()
            PdfInspectionReportGenerator.generateReportFile(app, payload)
        }

    private fun buildAdHocPayload(): ExportTicketPayload {
        val s = uiState.value
        return ExportTicketPayload(
            id = UUID.randomUUID().toString(),
            customerName = "Field Inspection",
            unitTag = "Condenser-1",
            refrigerantCode = s.activeRefrigerant.code,
            meteringType = s.settings.meteringType.name,
            suctionPsig = s.settings.suctionPsig,
            liquidPsig = s.settings.liquidPsig,
            suctionLineTempF = s.settings.suctionLineTempF,
            liquidLineTempF = s.settings.liquidLineTempF,
            superheatF = s.diagnosis.superheatF,
            subcoolingF = s.diagnosis.subcoolingF,
            verdict = s.diagnosis.verdict.name,
            notes = "",
            createdAtEpochMs = System.currentTimeMillis(),
        )
    }

    fun importTicketsFromJsonUri(
        uri: Uri,
        onComplete: (Result<Int>) -> Unit,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val res =
                runCatching {
                    val bytes = app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: error("Stream unavailable")
                    val decoded = TicketJsonSerializer.decodeBounded(bytes).getOrThrow()
                    val entities =
                        decoded.map { p ->
                            val spec =
                                RefrigerantCatalog.findByCode(p.refrigerantCode)
                                    ?: RefrigerantCatalog.all.first()
                            ServiceTicketEntity(
                                id = p.id.ifBlank { UUID.randomUUID().toString() },
                                customerName = p.customerName,
                                unitTag = p.unitTag,
                                refrigerantId = spec.id,
                                refrigerantCode = spec.code,
                                meteringType = p.meteringType,
                                suctionPsig = p.suctionPsig,
                                liquidPsig = p.liquidPsig,
                                suctionLineTempF = p.suctionLineTempF,
                                liquidLineTempF = p.liquidLineTempF,
                                superheatF = p.superheatF,
                                subcoolingF = p.subcoolingF,
                                verdict = p.verdict,
                                notes = p.notes,
                                createdAtEpochMs = p.createdAtEpochMs,
                            )
                        }
                    ticketDao.upsertAll(entities)
                    entities.size
                }
            withContext(Dispatchers.Main) { onComplete(res) }
        }
    }

    fun launchBilling(
        activity: Activity,
        productId: String,
    ) = billingRepo.launchPurchase(activity, productId)

    fun restorePurchases() = billingRepo.restorePurchases()

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch { cloudSync.signInWithGoogle(activity) }
    }

    fun signOut() = cloudSync.signOut()

    fun syncCloudNow(onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val current = uiState.value
            onResult(cloudSync.syncRecords(current.tickets, current.assets, current.settings))
        }
    }
}
