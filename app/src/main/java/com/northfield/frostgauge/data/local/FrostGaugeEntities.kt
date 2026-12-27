package com.northfield.frostgauge.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.frostgauge.domain.ExportTicketPayload

@Entity(tableName = "service_tickets")
data class ServiceTicketEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val unitTag: String,
    val refrigerantId: String,
    val refrigerantCode: String,
    val meteringType: String,
    val suctionPsig: Double,
    val liquidPsig: Double,
    val suctionLineTempF: Double,
    val liquidLineTempF: Double,
    val superheatF: Double,
    val subcoolingF: Double,
    val verdict: String,
    val notes: String,
    val createdAtEpochMs: Long,
    val syncedAtEpochMs: Long? = null,
) {
    fun toExportPayload(): ExportTicketPayload =
        ExportTicketPayload(
            id = id,
            customerName = customerName,
            unitTag = unitTag,
            refrigerantCode = refrigerantCode,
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

@Entity(tableName = "rack_assets")
data class RackAssetEntity(
    @PrimaryKey val id: String,
    val siteName: String,
    val unitTag: String,
    val manufacturer: String,
    val modelNumber: String,
    val refrigerantId: String,
    val meteringType: String,
    val targetSubcoolingF: Double,
    val factoryChargeOz: Double,
    val notes: String,
    val updatedAtEpochMs: Long,
)
