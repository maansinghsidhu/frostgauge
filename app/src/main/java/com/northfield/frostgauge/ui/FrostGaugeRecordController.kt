package com.northfield.frostgauge.ui

import android.net.Uri
import com.northfield.frostgauge.FrostGaugeApplication
import com.northfield.frostgauge.data.local.RackAssetEntity
import com.northfield.frostgauge.data.local.ServiceTicketEntity
import com.northfield.frostgauge.domain.CsvSanitizer
import com.northfield.frostgauge.domain.ExportTicketPayload
import com.northfield.frostgauge.domain.PdfInspectionReportGenerator
import com.northfield.frostgauge.domain.PlainTextTicketFormatter
import com.northfield.frostgauge.domain.RefrigerantCatalog
import com.northfield.frostgauge.domain.TicketJsonSerializer
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FrostGaugeRecordController(
    private val app: FrostGaugeApplication,
    private val scope: CoroutineScope,
    private val stateProvider: () -> FrostGaugeUiState,
) {
    private val ticketDao = app.database.serviceTicketDao()
    private val assetDao = app.database.rackAssetDao()

    fun saveTicket(
        customerName: String,
        unitTag: String,
        notes: String,
    ) {
        val state = stateProvider()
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
        scope.launch(Dispatchers.IO) { ticketDao.upsert(entity) }
    }

    fun deleteTicket(id: String) {
        scope.launch(Dispatchers.IO) { ticketDao.deleteById(id) }
    }

    fun saveAsset(asset: RackAssetEntity) {
        scope.launch(Dispatchers.IO) { assetDao.upsert(asset) }
    }

    fun deleteAsset(id: String) {
        scope.launch(Dispatchers.IO) { assetDao.deleteById(id) }
    }

    fun exportCsv(): String = CsvSanitizer.exportTicketsCsv(stateProvider().tickets.map { it.toExportPayload() })

    fun exportPlainText(): String {
        val first = stateProvider().tickets.firstOrNull() ?: buildAdHocPayload()
        return PlainTextTicketFormatter.formatTicket(first.toExportPayloadOrSelf())
    }

    suspend fun generateLatestPdfReport(): File =
        withContext(Dispatchers.IO) {
            val payload = stateProvider().tickets.firstOrNull()?.toExportPayload() ?: buildAdHocPayload()
            PdfInspectionReportGenerator.generateReportFile(app, payload)
        }

    fun importTicketsFromJsonUri(
        uri: Uri,
        onComplete: (Result<Int>) -> Unit,
    ) {
        scope.launch(Dispatchers.IO) {
            val res =
                runCatching {
                    val bytes = app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: error("Stream unavailable")
                    val decoded = TicketJsonSerializer.decodeBounded(bytes).getOrThrow()
                    val entities = decoded.map { it.toEntity() }
                    ticketDao.upsertAll(entities)
                    entities.size
                }
            withContext(Dispatchers.Main) { onComplete(res) }
        }
    }

    private fun buildAdHocPayload(): ExportTicketPayload {
        val s = stateProvider()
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
}

private fun Any.toExportPayloadOrSelf(): ExportTicketPayload =
    when (this) {
        is ServiceTicketEntity -> this.toExportPayload()
        is ExportTicketPayload -> this
        else -> error("Unsupported payload type")
    }

private fun ExportTicketPayload.toEntity(): ServiceTicketEntity {
    val spec = RefrigerantCatalog.findByCode(refrigerantCode) ?: RefrigerantCatalog.all.first()
    return ServiceTicketEntity(
        id = id.ifBlank { UUID.randomUUID().toString() },
        customerName = customerName,
        unitTag = unitTag,
        refrigerantId = spec.id,
        refrigerantCode = spec.code,
        meteringType = meteringType,
        suctionPsig = suctionPsig,
        liquidPsig = liquidPsig,
        suctionLineTempF = suctionLineTempF,
        liquidLineTempF = liquidLineTempF,
        superheatF = superheatF,
        subcoolingF = subcoolingF,
        verdict = verdict,
        notes = notes,
        createdAtEpochMs = createdAtEpochMs,
    )
}
