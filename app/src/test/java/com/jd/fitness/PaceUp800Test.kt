package com.jd.fitness

import com.jd.fitness.data.intelligence.OnnxFoodClassifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp800Test {
    @Test
    fun topKLogits_returnsSortedCandidatesWithNutritionMapping() {
        val logits = FloatArray(10) { 0f }
        logits[5] = 4.0f // cholebhature
        logits[8] = 2.0f // dal
        logits[3] = 1.0f // naan
        val pred = OnnxFoodClassifier.classifyLogits(logits)
        assertEquals("cholebhature", pred.label)
        assertEquals(3, pred.alternatives.size)
        assertEquals("Chole Bhature", pred.alternatives[0].matchedFoodName)
        assertEquals("Dal Tadka", pred.alternatives[1].matchedFoodName)
        assertTrue(pred.requiresUserConfirmation)
    }
}
