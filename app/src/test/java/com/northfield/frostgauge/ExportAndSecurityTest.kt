package com.northfield.frostgauge

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.northfield.frostgauge.data.NameplateAiInterpreter
import com.northfield.frostgauge.domain.CsvSanitizer
import com.northfield.frostgauge.domain.ExportTicketPayload
import com.northfield.frostgauge.domain.PdfInspectionReportGenerator
import com.northfield.frostgauge.domain.PlainTextTicketFormatter
import com.northfield.frostgauge.domain.TicketJsonSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ExportAndSecurityTest {
    @Test
    fun csvSanitizerNeutralizesFormulaPrefixes() {
        assertEquals("'=CMD()", CsvSanitizer.escapeCell("=CMD()"))
        assertEquals("'+123", CsvSanitizer.escapeCell("+123"))
        assertEquals("'-SUM(A1)", CsvSanitizer.escapeCell("-SUM(A1)"))
        assertEquals("'@evil", CsvSanitizer.escapeCell("@evil"))
        assertEquals("\"'=1,2\"", CsvSanitizer.escapeCell("=1,2"))
    }

    @Test
    fun jsonImportRejectsOversizedPayloadsAndEnforcesItemCap() {
        val huge = ByteArray(TicketJsonSerializer.MAX_IMPORT_BYTES + 10) { 'a'.code.toByte() }
        assertTrue(TicketJsonSerializer.decodeBounded(huge).isFailure)

        val tooMany =
            (1..260).map { i ->
                samplePayload(id = "id-$i")
            }
        val encodedMany = TicketJsonSerializer.encode(tooMany).encodeToByteArray()
        assertTrue(TicketJsonSerializer.decodeBounded(encodedMany).isFailure)

        val valid = listOf(samplePayload(id = "ticket-1"))
        val encodedValid = TicketJsonSerializer.encode(valid).encodeToByteArray()
        val decoded = TicketJsonSerializer.decodeBounded(encodedValid).getOrThrow()
        assertEquals(1, decoded.size)
        assertEquals("ticket-1", decoded.first().id)
    }

    @Test
    fun plainTextAndPdfReportGenerateCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val payload = samplePayload("pdf-check-1")
        val text = PlainTextTicketFormatter.formatTicket(payload)
        assertTrue(text.contains("R-454B"))
        assertTrue(text.contains("Northfield Bakery"))

        val pdfFile = PdfInspectionReportGenerator.generateReportFile(context, payload)
        assertTrue(pdfFile.exists())
        assertTrue(pdfFile.length() > 100L)
    }

    @Test
    fun aiInterpreterFallsBackCleanlyWithoutFirebase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val interpreter = NameplateAiInterpreter(context)
        val fallback = interpreter.offlineFallbackSample()
        assertEquals("R-454B", fallback.refrigerantCode)
        assertTrue(fallback.isOfflinePreview)
    }

    private fun samplePayload(id: String): ExportTicketPayload =
        ExportTicketPayload(
            id = id,
            customerName = "Northfield Bakery",
            unitTag = "RTU-2",
            refrigerantCode = "R-454B",
            meteringType = "TXV",
            suctionPsig = 108.0,
            liquidPsig = 340.0,
            suctionLineTempF = 51.0,
            liquidLineTempF = 99.0,
            superheatF = 10.2,
            subcoolingF = 9.8,
            verdict = "OPTIMAL",
            notes = "Clean coil",
            createdAtEpochMs = 1_700_000_000_000L,
        )
}
