package com.jd.fitness

import com.jd.fitness.data.intelligence.OnnxFoodClassifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp790Test {
    @Test
    fun classifyLogits_highConfidence_returnsExpectedIndianFoodClass() {
        val logits = FloatArray(10) { 0f }
        logits[3] = 5.0f // naan
        val pred = OnnxFoodClassifier.classifyLogits(logits, confidenceThreshold = 0.45f)
        assertEquals("naan", pred.label)
        assertFalse(pred.isLowConfidence)
        assertTrue(pred.requiresUserConfirmation)
        assertTrue(pred.confidence > 0.8f)
    }

    @Test
    fun classifyLogits_uniformLogits_flagsLowConfidenceAsUnknown() {
        val logits = FloatArray(10) { 0.1f }
        val pred = OnnxFoodClassifier.classifyLogits(logits, confidenceThreshold = 0.45f)
        assertEquals("unknown", pred.label)
        assertTrue(pred.isLowConfidence)
    }
}
