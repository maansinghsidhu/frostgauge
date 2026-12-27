package com.northfield.frostgauge.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class NameplateScanResult(
    val manufacturer: String,
    val modelNumber: String,
    val refrigerantCode: String,
    val factoryChargeOz: Double,
    val targetSubcoolingF: Double,
    val faultCode: String,
    val repairNote: String,
    val isOfflinePreview: Boolean = false,
)

class NameplateAiInterpreter(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun interpretImageUri(uri: Uri): NameplateScanResult =
        withContext(Dispatchers.IO) {
            val bitmap = decodeScaledBitmap(uri) ?: return@withContext offlineFallbackSample()
            if (FirebaseApp.getApps(context).isEmpty()) {
                return@withContext offlineFallbackSample()
            }
            runCatching {
                val model =
                    Firebase.ai(backend = GenerativeBackend.googleAI())
                        .generativeModel("gemini-2.5-flash")
                val prompt =
                    content {
                        image(bitmap)
                        text(
                            "Extract HVAC condenser nameplate or controller fault data as strict JSON with keys: " +
                                "manufacturer, modelNumber, refrigerantCode (e.g. R-454B, R-410A, R-32), " +
                                "factoryChargeOz (number), targetSubcoolingF (number), faultCode, repairNote.",
                        )
                    }
                val responseText = model.generateContent(prompt).text.orEmpty()
                parseModelJson(responseText) ?: offlineFallbackSample()
            }.getOrElse {
                offlineFallbackSample()
            }
        }

    fun offlineFallbackSample(): NameplateScanResult =
        NameplateScanResult(
            manufacturer = "Carrier / ComfortMaker",
            modelNumber = "25VNA436A003",
            refrigerantCode = "R-454B",
            factoryChargeOz = 112.0,
            targetSubcoolingF = 11.0,
            faultCode = "E-42 (Low Suction Superheat Lockout)",
            repairNote = "Verify A2L mitigation board airflow, confirm 11°F liquid subcooling at 85°F ambient.",
            isOfflinePreview = true,
        )

    private fun decodeScaledBitmap(uri: Uri): Bitmap? {
        val bytes =
            context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes()
            }
        val isValid = bytes != null && bytes.isNotEmpty() && bytes.size <= 12 * 1024 * 1024
        return if (isValid && bytes != null) {
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        } else {
            null
        }
    }

    private fun parseModelJson(raw: String): NameplateScanResult? {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        val slice = raw.substring(start, end + 1)
        return runCatching { json.decodeFromString<NameplateScanResult>(slice) }.getOrNull()
    }
}
