package com.northfield.frostgauge.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.frostgauge.BuildConfig
import com.northfield.frostgauge.FrostGaugeApplication
import com.northfield.frostgauge.data.AppTier
import com.northfield.frostgauge.data.BillingUiState
import com.northfield.frostgauge.data.CloudAuthState
import com.northfield.frostgauge.data.NameplateScanResult
import com.northfield.frostgauge.data.UserSettings
import com.northfield.frostgauge.data.local.RackAssetEntity
import com.northfield.frostgauge.data.local.ServiceTicketEntity
import com.northfield.frostgauge.domain.ChargeDiagnosis
import com.northfield.frostgauge.domain.ManifoldReadings
import com.northfield.frostgauge.domain.MeteringType
import com.northfield.frostgauge.domain.PtEngine
import com.northfield.frostgauge.domain.PtRow
import com.northfield.frostgauge.domain.RefrigerantCatalog
import com.northfield.frostgauge.domain.RefrigerantSpec
import com.northfield.frostgauge.domain.UnitSystem
import com.northfield.frostgauge.notifications.RooftopHudSnapshot
import com.northfield.frostgauge.widget.FrostGaugeWidget
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
            readings = UserSettings().toManifoldReadings(),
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

private fun UserSettings.toManifoldReadings(): ManifoldReadings =
    ManifoldReadings(
        suctionPsig = suctionPsig,
        liquidPsig = liquidPsig,
        suctionLineTempF = suctionLineTempF,
        liquidLineTempF = liquidLineTempF,
        meteringType = meteringType,
        targetSubcoolingF = targetSubcoolingF,
        indoorWetBulbF = indoorWetBulbF,
        outdoorDryBulbF = outdoorDryBulbF,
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
            val diagnosis = PtEngine.diagnose(spec, settings.toManifoldReadings(), settings.elevationFt)
            val tier =
                if (billing.hasPlayPro || (BuildConfig.DEBUG && settings.testProPreviewEnabled)) {
                    AppTier.PRO
                } else {
                    AppTier.FREE
                }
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

    val records = FrostGaugeRecordController(app, viewModelScope) { uiState.value }
    val account = FrostGaugeAccountController(app, viewModelScope) { uiState.value }

    fun selectRefrigerant(
        id: String,
        overrideMetering: MeteringType? = null,
        overrideTargetScF: Double? = null,
    ) {
        val spec = RefrigerantCatalog.findById(id)
        val current = uiState.value.settings
        val midSuction = PtEngine.saturationPressurePsig(spec.dewCurve, 40.0, current.elevationFt)
        val midLiquid = PtEngine.saturationPressurePsig(spec.bubbleCurve, 105.0, current.elevationFt)
        val targetSc = (overrideTargetScF ?: spec.defaultTargetSubcoolingF).coerceIn(2.0, 25.0)
        viewModelScope.launch {
            settingsRepo.updateSelectedRefrigerant(spec.id)
            settingsRepo.saveManifoldReadings(
                ManifoldReadings(
                    suctionPsig = midSuction.coerceIn(-15.0, spec.maxLowSidePsig),
                    liquidPsig = midLiquid.coerceIn(0.0, spec.maxHighSidePsig),
                    suctionLineTempF = 51.0,
                    liquidLineTempF = 105.0 - targetSc,
                    meteringType = overrideMetering ?: current.meteringType,
                    targetSubcoolingF = targetSc,
                    indoorWetBulbF = current.indoorWetBulbF,
                    outdoorDryBulbF = current.outdoorDryBulbF,
                ),
            )
            if (auxState.value.isRooftopHudPinned) publishRooftopHud()
        }
    }

    fun updateManifold(transform: (UserSettings, RefrigerantSpec) -> UserSettings) {
        val current = uiState.value
        val updated = transform(current.settings, current.activeRefrigerant)
        viewModelScope.launch {
            settingsRepo.saveManifoldReadings(
                ManifoldReadings(
                    suctionPsig = updated.suctionPsig.coerceIn(-25.0, current.activeRefrigerant.maxLowSidePsig),
                    liquidPsig = updated.liquidPsig.coerceIn(0.0, current.activeRefrigerant.maxHighSidePsig),
                    suctionLineTempF = updated.suctionLineTempF.coerceIn(-40.0, 160.0),
                    liquidLineTempF = updated.liquidLineTempF.coerceIn(30.0, 180.0),
                    meteringType = updated.meteringType,
                    targetSubcoolingF = updated.targetSubcoolingF.coerceIn(2.0, 25.0),
                    indoorWetBulbF = updated.indoorWetBulbF.coerceIn(45.0, 80.0),
                    outdoorDryBulbF = updated.outdoorDryBulbF.coerceIn(50.0, 125.0),
                ),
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

    fun loadAssetIntoManifold(asset: RackAssetEntity) {
        val metering = runCatching { MeteringType.valueOf(asset.meteringType) }.getOrDefault(MeteringType.TXV)
        selectRefrigerant(
            id = asset.refrigerantId,
            overrideMetering = metering,
            overrideTargetScF = asset.targetSubcoolingF,
        )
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
        selectRefrigerant(
            id = spec.id,
            overrideMetering = MeteringType.TXV,
            overrideTargetScF = result.targetSubcoolingF,
        )
        records.saveAsset(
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
            RooftopHudSnapshot(
                refrigerantCode = state.activeRefrigerant.code,
                verdictLabel = state.diagnosis.verdict.name.replace('_', ' '),
                suctionLabel = UnitFormatter.pressure(state.settings.suctionPsig, unit),
                liquidLabel = UnitFormatter.pressure(state.settings.liquidPsig, unit),
                superheatLabel = UnitFormatter.deltaTemp(state.diagnosis.superheatF, unit),
                subcoolingLabel = UnitFormatter.deltaTemp(state.diagnosis.subcoolingF, unit),
            ),
        )
    }
}
