package com.jd.fitness.data.intelligence

import android.graphics.Bitmap
import com.jd.fitness.data.nutrition.FoodImageProcessor

sealed class VisionInferenceResult {
    data class Classified(
        val label: String,
        val confidence: Float,
        val matchedFood: OfflineFoodItem?
    ) : VisionInferenceResult()

    data class ModelNotBundled(
        val reason: String = "On-device LiteRT/TFLite food model (.tflite) is not bundled yet. Use offline food search or manual entry."
    ) : VisionInferenceResult()
}

interface OnDeviceFoodClassifier {
    fun isModelAvailable(): Boolean
    fun classify(preprocessedJpeg: ByteArray): VisionInferenceResult
}

/**
 * Default offline-safe boundary when no .tflite model is bundled.
 * Never fabricates computer-vision predictions.
 */
class UnbundledOnDeviceFoodClassifier : OnDeviceFoodClassifier {
    override fun isModelAvailable(): Boolean = false

    override fun classify(preprocessedJpeg: ByteArray): VisionInferenceResult {
        return VisionInferenceResult.ModelNotBundled()
    }
}

object PaceUpVisionPipeline {
    fun preprocess(bitmap: Bitmap): ByteArray = FoodImageProcessor.compressAndResize(bitmap)

    fun searchOfflineFallback(query: String): List<OfflineFoodItem> {
        return PaceUpNutritionIntelligence.search(query)
    }
}
