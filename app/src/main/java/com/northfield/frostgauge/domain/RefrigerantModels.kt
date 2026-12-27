package com.northfield.frostgauge.domain

import kotlinx.serialization.Serializable

enum class SafetyClass(val label: String) {
    A1("A1"),
    A2L("A2L"),
    A3("A3"),
    B2L("B2L"),
}

enum class RefrigerantCategory {
    A2L_HFO,
    HFC,
    HCFC_RETROFIT,
    NATURAL,
}

enum class UnitSystem {
    IMPERIAL,
    METRIC,
}

enum class MeteringType {
    TXV,
    FIXED_ORIFICE,
}

enum class ChargeVerdict {
    OPTIMAL,
    UNDERCHARGED,
    OVERCHARGED,
    RESTRICTION,
    LOW_LOAD,
}

data class AntoineCurve(
    val a: Double,
    val b: Double,
    val c: Double,
)

data class RefrigerantSpec(
    val id: String,
    val code: String,
    val name: String,
    val chemicalSummary: String,
    val category: RefrigerantCategory,
    val safetyClass: SafetyClass,
    val gwp: Int,
    val bubbleCurve: AntoineCurve,
    val dewCurve: AntoineCurve,
    val maxLowSidePsig: Double,
    val maxHighSidePsig: Double,
    val defaultTargetSubcoolingF: Double,
    val isZeotropic: Boolean,
)

data class PtRow(
    val tempF: Double,
    val tempC: Double,
    val bubblePsig: Double,
    val dewPsig: Double,
    val bubbleBar: Double,
    val dewBar: Double,
    val glideF: Double,
)

data class ChargeDiagnosis(
    val verdict: ChargeVerdict,
    val superheatF: Double,
    val subcoolingF: Double,
    val targetSuperheatF: Double,
    val targetSubcoolingF: Double,
    val suctionDewTempF: Double,
    val suctionBubbleTempF: Double,
    val liquidBubbleTempF: Double,
    val liquidDewTempF: Double,
    val suctionGlideF: Double,
    val liquidGlideF: Double,
    val healthScore: Float,
)

@Serializable
data class ExportTicketPayload(
    val id: String,
    val customerName: String,
    val unitTag: String,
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
)

data class ManifoldReadings(
    val suctionPsig: Double,
    val liquidPsig: Double,
    val suctionLineTempF: Double,
    val liquidLineTempF: Double,
    val meteringType: MeteringType,
    val targetSubcoolingF: Double,
    val indoorWetBulbF: Double,
    val outdoorDryBulbF: Double,
)
