package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpInsightsEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp640Test {

    @Test
    fun `unified daily summary distinguishes missing data from zero`() {
        val emptyCtx = PaceUpUserContext(0, 10000, 0, 2000, 0f, 0, 2500, 0, 0, 0)
        val summary = PaceUpInsightsEngine.buildUnifiedDailySummary(emptyCtx)
        assertEquals("No meals logged", summary.nutritionSummary)
        assertEquals("No habits configured", summary.habitSummary)
        assertEquals(0, summary.momentumScore)

        val activeCtx = PaceUpUserContext(5000, 10000, 1400, 2000, 60f, 1500, 2500, 3, 4, 2)
        val activeSummary = PaceUpInsightsEngine.buildUnifiedDailySummary(activeCtx)
        assertTrue(activeSummary.nutritionSummary.contains("1400/2000"))
        assertTrue(activeSummary.habitSummary.contains("3/4"))
        assertTrue(activeSummary.momentumScore > 0)
    }
}
