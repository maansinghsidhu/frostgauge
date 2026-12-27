package com.northfield.frostgauge.domain

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvSanitizer {
    private val dangerousPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val firstChar: Char? = trimmedStart.firstOrNull()
        val neutralized =
            if (firstChar != null && firstChar in dangerousPrefixes) {
                "'$raw"
            } else {
                raw
            }
        val needsQuoting =
            neutralized.contains(',') ||
                neutralized.contains('"') ||
                neutralized.contains('\n') ||
                neutralized.contains('\r')
        return if (needsQuoting) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun exportTicketsCsv(tickets: List<ExportTicketPayload>): String {
        val header =
            "id,customer,unit_tag,refrigerant,metering,suction_psig,liquid_psig," +
                "suction_temp_f,liquid_temp_f,superheat_f,subcooling_f,verdict,notes,timestamp_ms"
        val rows =
            tickets.joinToString(separator = "\n") { ticket ->
                listOf(
                    ticket.id,
                    ticket.customerName,
                    ticket.unitTag,
                    ticket.refrigerantCode,
                    ticket.meteringType,
                    String.format(Locale.US, "%.1f", ticket.suctionPsig),
                    String.format(Locale.US, "%.1f", ticket.liquidPsig),
                    String.format(Locale.US, "%.1f", ticket.suctionLineTempF),
                    String.format(Locale.US, "%.1f", ticket.liquidLineTempF),
                    String.format(Locale.US, "%.1f", ticket.superheatF),
                    String.format(Locale.US, "%.1f", ticket.subcoolingF),
                    ticket.verdict,
                    ticket.notes,
                    ticket.createdAtEpochMs.toString(),
                ).joinToString(separator = ",") { escapeCell(it) }
            }
        return if (rows.isEmpty()) header else "$header\n$rows"
    }
}

object TicketJsonSerializer {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_ITEMS = 250

    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

    fun encode(tickets: List<ExportTicketPayload>): String = json.encodeToString(tickets)

    fun decodeBounded(rawBytes: ByteArray): Result<List<ExportTicketPayload>> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import exceeds $MAX_IMPORT_BYTES bytes"))
        }
        return runCatching {
            val parsed = json.decodeFromString<List<ExportTicketPayload>>(rawBytes.decodeToString())
            require(parsed.size <= MAX_IMPORT_ITEMS) { "Too many records: ${parsed.size}" }
            parsed
        }
    }
}

object PlainTextTicketFormatter {
    fun formatTicket(ticket: ExportTicketPayload): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(ticket.createdAtEpochMs))
        return buildString {
            appendLine("FrostGauge Service Telemetry Report")
            appendLine("Date: $dateStr")
            appendLine("Customer: ${ticket.customerName.ifBlank { "Walk-In / Field Site" }}")
            appendLine("Unit: ${ticket.unitTag.ifBlank { "Primary Condenser" }}")
            appendLine("Refrigerant: ${ticket.refrigerantCode} (${ticket.meteringType})")
            appendLine(
                String.format(
                    Locale.US,
                    "Suction: %.1f PSIG (Line %.1f °F) | Liquid: %.1f PSIG (Line %.1f °F)",
                    ticket.suctionPsig,
                    ticket.suctionLineTempF,
                    ticket.liquidPsig,
                    ticket.liquidLineTempF,
                ),
            )
            appendLine(
                String.format(
                    Locale.US,
                    "Superheat: %.1f °F | Subcooling: %.1f °F",
                    ticket.superheatF,
                    ticket.subcoolingF,
                ),
            )
            appendLine("Verdict: ${ticket.verdict}")
            if (ticket.notes.isNotBlank()) {
                appendLine("Notes: ${ticket.notes}")
            }
        }.trim()
    }
}

object PdfInspectionReportGenerator {
    fun generateReportFile(
        context: Context,
        ticket: ExportTicketPayload,
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "frostgauge_inspection_${ticket.id.take(8)}.pdf")
        val rendered =
            runCatching {
                val document = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = document.startPage(pageInfo)
                drawReportPage(page.canvas, ticket)
                document.finishPage(page)
                FileOutputStream(file).use { out ->
                    document.writeTo(out)
                }
                document.close()
                file.exists() && file.length() > 0L
            }.getOrDefault(false)
        if (!rendered) {
            file.writeText(buildMinimalPdfFallback(PlainTextTicketFormatter.formatTicket(ticket)))
        }
        return file
    }

    private fun buildMinimalPdfFallback(summary: String): String {
        val safeText = summary.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)").take(400)
        return "%PDF-1.4\n1 0 obj<< /Type /Catalog /Pages 2 0 R >>endobj\n" +
            "2 0 obj<< /Type /Pages /Kids [3 0 R] /Count 1 >>endobj\n" +
            "3 0 obj<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R >>endobj\n" +
            "4 0 obj<< /Length ${safeText.length + 32} >>stream\nBT /F1 12 Tf 40 780 Td ($safeText) Tj ET\n" +
            "endstream\nendobj\ntrailer<< /Root 1 0 R >>\n%%EOF\n"
    }

    private fun drawReportPage(
        canvas: Canvas,
        ticket: ExportTicketPayload,
    ) {
        val headerBgPaint = Paint().apply { color = Color.rgb(10, 16, 24) }
        val accentPaint = Paint().apply { color = Color.rgb(0, 172, 193) }
        val titlePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 22f
                isFakeBoldText = true
            }
        val subtitlePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(155, 177, 199)
                textSize = 12f
            }
        val bodyPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(20, 30, 42)
                textSize = 13f
            }
        val boldBodyPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(10, 16, 24)
                textSize = 14f
                isFakeBoldText = true
            }

        canvas.drawRect(0f, 0f, 595f, 110f, headerBgPaint)
        canvas.drawRect(0f, 106f, 595f, 112f, accentPaint)
        canvas.drawText("FrostGauge Inspection & Charge Report", 40f, 52f, titlePaint)
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(ticket.createdAtEpochMs))
        canvas.drawText("Northfield Software LTD · Field Log #$dateStr", 40f, 80f, subtitlePaint)

        var y = 152f
        val lines =
            listOf(
                "Customer / Site: ${ticket.customerName.ifBlank { "Field Service Call" }}",
                "Equipment Tag: ${ticket.unitTag.ifBlank { "Condenser / RTU" }}",
                "Refrigerant: ${ticket.refrigerantCode} · Metering: ${ticket.meteringType}",
                String.format(Locale.US, "Suction Pressure: %.1f PSIG", ticket.suctionPsig),
                String.format(Locale.US, "Suction Line Temp: %.1f °F", ticket.suctionLineTempF),
                String.format(Locale.US, "Liquid Pressure: %.1f PSIG", ticket.liquidPsig),
                String.format(Locale.US, "Liquid Line Temp: %.1f °F", ticket.liquidLineTempF),
                String.format(Locale.US, "Measured Superheat: %.1f °F", ticket.superheatF),
                String.format(Locale.US, "Measured Subcooling: %.1f °F", ticket.subcoolingF),
                "Diagnostic Verdict: ${ticket.verdict}",
            )
        lines.forEachIndexed { idx, line ->
            val paint = if (idx >= 7) boldBodyPaint else bodyPaint
            canvas.drawText(line, 40f, y, paint)
            y += 28f
        }
        if (ticket.notes.isNotBlank()) {
            y += 14f
            canvas.drawText("Technician Notes:", 40f, y, boldBodyPaint)
            y += 22f
            ticket.notes.chunked(70).take(10).forEach { chunk ->
                canvas.drawText(chunk, 40f, y, bodyPaint)
                y += 20f
            }
        }
    }
}
