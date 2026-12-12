package com.jd.fitness.data.nutrition

import android.graphics.Bitmap
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@Serializable
data class ScannedFoodItem(
    val id: String,
    val name: String,
    val quantity: Float = 1f,
    val unit: String = "serving",
    val baseCalories: Int,
    val baseProteinG: Float,
    val baseCarbsG: Float,
    val baseFatG: Float,
    val fiberG: Float? = null,
    val sugarG: Float? = null,
    val confidence: Float = 0.75f,
    val uncertaintyNote: String? = null,
    val dataSource: String = "AI Vision Estimate",
    val preparationMethod: String = ""
) {
    val scaledCalories: Int get() = (baseCalories * quantity).roundToInt().coerceAtLeast(0)
    val scaledProteinG: Float get() = (baseProteinG * quantity).coerceAtLeast(0f)
    val scaledCarbsG: Float get() = (baseCarbsG * quantity).coerceAtLeast(0f)
    val scaledFatG: Float get() = (baseFatG * quantity).coerceAtLeast(0f)
}

data class FoodAnalysisResult(
    val items: List<ScannedFoodItem>,
    val analysisNote: String? = null
) {
    val totalCalories: Int get() = items.sumOf { it.scaledCalories }
    val totalProteinG: Float get() = items.sumOf { it.scaledProteinG.toDouble() }.toFloat()
    val totalCarbsG: Float get() = items.sumOf { it.scaledCarbsG.toDouble() }.toFloat()
    val totalFatG: Float get() = items.sumOf { it.scaledFatG.toDouble() }.toFloat()
}

sealed class FoodScanOutcome {
    data class Success(val result: FoodAnalysisResult) : FoodScanOutcome()
    data class Error(val message: String, val isConfigurationMissing: Boolean = false) : FoodScanOutcome()
}

object FoodImageProcessor {
    private const val MAX_DIMENSION = 1024
    private const val MAX_BYTES = 2 * 1024 * 1024 // 2 MB

    fun compressAndResize(bitmap: Bitmap): ByteArray {
        val width = bitmap.width
        val height = bitmap.height
        val scale = if (width > MAX_DIMENSION || height > MAX_DIMENSION) {
            minOf(MAX_DIMENSION.toFloat() / width, MAX_DIMENSION.toFloat() / height)
        } else {
            1f
        }
        val targetW = (width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (height * scale).roundToInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        } else {
            bitmap
        }

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
        if (scaled !== bitmap) {
            scaled.recycle()
        }
        val bytes = out.toByteArray()
        require(bytes.size <= MAX_BYTES) { "Compressed image exceeds 2 MB limit" }
        return bytes
    }
}

object FoodAnalysisParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun parseResponse(rawJson: String): FoodScanOutcome {
        return try {
            val root = json.parseToJsonElement(rawJson).jsonObject
            val itemsArray: JsonArray = root["items"]?.jsonArray
                ?: return FoodScanOutcome.Error("AI response missing 'items' array")

            val parsed = itemsArray.mapIndexedNotNull { index, el ->
                val obj = el as? JsonObject ?: return@mapIndexedNotNull null
                val name = obj["name"]?.jsonPrimitive?.contentOrNull?.trim()
                if (name.isNullOrBlank()) return@mapIndexedNotNull null

                val qty = obj["quantity"]?.jsonPrimitive?.floatOrNull?.coerceAtLeast(0.1f) ?: 1f
                val unit = obj["unit"]?.jsonPrimitive?.contentOrNull?.ifBlank { "serving" } ?: "serving"
                val cal = obj["calories"]?.jsonPrimitive?.intOrNull?.coerceAtLeast(0) ?: 0
                val pro = obj["protein_g"]?.jsonPrimitive?.floatOrNull?.coerceAtLeast(0f) ?: 0f
                val carb = obj["carbs_g"]?.jsonPrimitive?.floatOrNull?.coerceAtLeast(0f) ?: 0f
                val fat = obj["fat_g"]?.jsonPrimitive?.floatOrNull?.coerceAtLeast(0f) ?: 0f
                val fiber = obj["fiber_g"]?.jsonPrimitive?.floatOrNull?.coerceAtLeast(0f)
                val sugar = obj["sugar_g"]?.jsonPrimitive?.floatOrNull?.coerceAtLeast(0f)
                val conf = obj["confidence"]?.jsonPrimitive?.floatOrNull?.coerceIn(0f, 1f) ?: 0.7f
                val uncertainty = obj["uncertainty_note"]?.jsonPrimitive?.contentOrNull
                val source = obj["data_source"]?.jsonPrimitive?.contentOrNull ?: "AI Vision Estimate"

                ScannedFoodItem(
                    id = "scan_${index}_${name.hashCode()}",
                    name = name,
                    quantity = qty,
                    unit = unit,
                    baseCalories = (cal / qty).roundToInt().coerceAtLeast(0),
                    baseProteinG = pro / qty,
                    baseCarbsG = carb / qty,
                    baseFatG = fat / qty,
                    fiberG = fiber,
                    sugarG = sugar,
                    confidence = conf,
                    uncertaintyNote = uncertainty,
                    dataSource = source
                )
            }

            if (parsed.isEmpty()) {
                FoodScanOutcome.Error("No food items could be identified in the image.")
            } else {
                val note = root["note"]?.jsonPrimitive?.contentOrNull
                FoodScanOutcome.Success(FoodAnalysisResult(items = parsed, analysisNote = note))
            }
        } catch (e: Exception) {
            FoodScanOutcome.Error("Invalid AI response format: ${e.message ?: "parse error"}")
        }
    }
}

class AiFoodRecognitionService(
    private val supabaseUrl: String,
    private val accessTokenProvider: () -> String?
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeFoodImage(jpegBytes: ByteArray): FoodScanOutcome = withContext(Dispatchers.IO) {
        if (supabaseUrl.isBlank() || !supabaseUrl.startsWith("https://")) {
            return@withContext FoodScanOutcome.Error(
                message = "AI Food Scanner backend is not configured. Deploy the 'food-analyze' Supabase Edge Function and configure SUPABASE_URL.",
                isConfigurationMissing = true
            )
        }

        val token = accessTokenProvider()
        if (token.isNullOrBlank()) {
            return@withContext FoodScanOutcome.Error(
                message = "Sign in to your PACEUP account in Settings to use AI Food Analysis.",
                isConfigurationMissing = true
            )
        }

        try {
            val base64Image = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            val payload = """{"image_base64":"$base64Image","cuisine_hint":"indian_and_global"}"""
            val request = Request.Builder()
                .url("${supabaseUrl.trimEnd('/')}/functions/v1/food-analyze")
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext FoodScanOutcome.Error(
                        "AI analysis failed (HTTP ${response.code}). Please retry."
                    )
                }
                FoodAnalysisParser.parseResponse(body)
            }
        } catch (e: Exception) {
            FoodScanOutcome.Error("Network error during food analysis: ${e.message ?: "unknown error"}")
        }
    }
}
