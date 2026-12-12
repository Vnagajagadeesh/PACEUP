package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpIntelligenceEngine
import com.jd.fitness.data.intelligence.PaceUpNutritionIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.data.intelligence.UnbundledOnDeviceFoodClassifier
import com.jd.fitness.data.intelligence.VisionInferenceResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUpIntelligence10Test {

    @Test
    fun `offline indian food search finds south indian staples and scales servings`() {
        val results = PaceUpNutritionIntelligence.search("dosa")
        assertTrue(results.any { it.name == "Masala Dosa" })
        val masalaDosa = results.first { it.name == "Masala Dosa" }
        val doubled = masalaDosa.scale(2f)
        assertEquals(700, doubled.caloriesPerServing)
    }

    @Test
    fun `intelligence engine generates recovery-aware training recommendation`() {
        val ctx = PaceUpUserContext(
            todaySteps = 4500,
            stepGoal = 10000,
            caloriesConsumed = 1200,
            calorieGoal = 2000,
            proteinG = 35f,
            waterMl = 800,
            completedHabits = 2,
            totalHabits = 5,
            workoutsLast7Days = 3,
            recoveryScore = 35
        )
        val (summary, recs) = PaceUpIntelligenceEngine.evaluate(ctx)
        assertTrue(summary.contains("Steps 45%"))
        assertTrue(recs.any { it.id == "train_active_recovery" })
        assertTrue(recs.any { it.id == "nut_protein_gap" })
        assertTrue(recs.any { it.id == "life_hydration" })
    }

    @Test
    fun `unbundled vision classifier honestly reports ModelNotBundled`() {
        val classifier = UnbundledOnDeviceFoodClassifier()
        assertFalse(classifier.isModelAvailable())
        val result = classifier.classify(ByteArray(10))
        assertTrue(result is VisionInferenceResult.ModelNotBundled)
    }
}
