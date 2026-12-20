package com.jd.fitness.data.intelligence

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.FloatBuffer
import kotlin.math.exp

data class OnnxFoodCandidate(
    val label: String,
    val confidence: Float,
    val matchedFoodName: String?
)

data class OnnxFoodPrediction(
    val label: String,
    val confidence: Float,
    val isLowConfidence: Boolean,
    val requiresUserConfirmation: Boolean = true,
    val alternatives: List<OnnxFoodCandidate> = emptyList()
)

object OnnxFoodClassifier {
    val LABELS = listOf(
        "kofta",
        "vadapav",
        "pakora",
        "naan",
        "kathiroll",
        "cholebhature",
        "jalebi",
        "pavbhaji",
        "dal",
        "paneer"
    )

    private val MEAN = floatArrayOf(0.485f, 0.456f, 0.406f)
    private val STD = floatArrayOf(0.229f, 0.224f, 0.225f)

    fun softmax(logits: FloatArray): FloatArray {
        if (logits.isEmpty()) return floatArrayOf()
        val maxVal = logits.maxOrNull() ?: 0f
        val exps = FloatArray(logits.size) { exp((logits[it] - maxVal).toDouble()).toFloat() }
        val sum = exps.sum().coerceAtLeast(1e-9f)
        return FloatArray(logits.size) { exps[it] / sum }
    }

    private val LABEL_TO_FOOD_NAME = mapOf(
        "kofta" to "Malai Kofta",
        "vadapav" to "Vada Pav",
        "pakora" to "Pakora",
        "naan" to "Butter Naan",
        "kathiroll" to "Kathi Roll",
        "cholebhature" to "Chole Bhature",
        "jalebi" to "Jalebi",
        "pavbhaji" to "Pav Bhaji",
        "dal" to "Dal Tadka",
        "paneer" to "Paneer Tikka"
    )

    fun mapLabelToIndianFood(label: String): String? = LABEL_TO_FOOD_NAME[label.lowercase()]

    fun topKLogits(logits: FloatArray, k: Int = 3): List<OnnxFoodCandidate> {
        val probs = softmax(logits)
        return probs.indices
            .sortedByDescending { probs[it] }
            .take(k)
            .map { idx ->
                val lbl = LABELS.getOrElse(idx) { "unknown" }
                OnnxFoodCandidate(
                    label = lbl,
                    confidence = probs[idx],
                    matchedFoodName = mapLabelToIndianFood(lbl)
                )
            }
    }

    fun classifyLogits(
        logits: FloatArray,
        confidenceThreshold: Float = 0.45f
    ): OnnxFoodPrediction {
        val probs = softmax(logits)
        if (probs.isEmpty()) {
            return OnnxFoodPrediction("unknown", 0f, isLowConfidence = true)
        }
        var bestIdx = 0
        for (i in 1 until probs.size) {
            if (probs[i] > probs[bestIdx]) bestIdx = i
        }
        val bestConf = probs[bestIdx]
        val label = LABELS.getOrElse(bestIdx) { "unknown" }
        val alternatives = topKLogits(logits, k = 3)
        return if (bestConf < confidenceThreshold) {
            OnnxFoodPrediction(
                label = "unknown",
                confidence = bestConf,
                isLowConfidence = true,
                alternatives = alternatives
            )
        } else {
            OnnxFoodPrediction(
                label = label,
                confidence = bestConf,
                isLowConfidence = false,
                alternatives = alternatives
            )
        }
    }

    fun preprocessBitmap(bitmap: Bitmap): FloatArray {
        val scaled = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
        val pixels = IntArray(224 * 224)
        scaled.getPixels(pixels, 0, 224, 0, 0, 224, 224)
        val out = FloatArray(3 * 224 * 224)
        val planeSize = 224 * 224
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = ((c shr 16) and 0xFF) / 255f
            val g = ((c shr 8) and 0xFF) / 255f
            val b = (c and 0xFF) / 255f
            out[i] = (r - MEAN[0]) / STD[0]
            out[planeSize + i] = (g - MEAN[1]) / STD[1]
            out[2 * planeSize + i] = (b - MEAN[2]) / STD[2]
        }
        return out
    }

    private fun ensureModelFiles(context: Context): File {
        val dir = File(context.filesDir, "ml").apply { mkdirs() }
        for (name in listOf("paceup_indian_food.onnx", "paceup_indian_food.onnx.data")) {
            val dst = File(dir, name)
            if (!dst.exists()) {
                context.assets.open("ml/$name").use { input ->
                    dst.outputStream().use { output -> input.copyTo(output) }
                }
            }
        }
        return File(dir, "paceup_indian_food.onnx")
    }

    suspend fun classify(
        context: Context,
        bitmap: Bitmap,
        confidenceThreshold: Float = 0.45f
    ): Result<OnnxFoodPrediction> = withContext(Dispatchers.Default) {
        runCatching {
            val modelFile = ensureModelFiles(context)
            val env = OrtEnvironment.getEnvironment()
            val inputData = preprocessBitmap(bitmap)
            env.createSession(modelFile.absolutePath, OrtSession.SessionOptions()).use { session ->
                OnnxTensor.createTensor(
                    env,
                    FloatBuffer.wrap(inputData),
                    longArrayOf(1, 3, 224, 224)
                ).use { tensor ->
                    session.run(mapOf("input" to tensor)).use { result ->
                        @Suppress("UNCHECKED_CAST")
                        val logits = (result[0].value as Array<FloatArray>)[0]
                        classifyLogits(logits, confidenceThreshold)
                    }
                }
            }
        }
    }
}
