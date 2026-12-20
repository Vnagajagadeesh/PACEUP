package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpExperienceLevel
import com.jd.fitness.data.intelligence.PaceUpLifestyleIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp650Test {

    @Test
    fun `habit consistency handles zero total safely`() {
        assertEquals(0, PaceUpLifestyleIntelligence.computeHabitConsistencyPct(0, 0))
        assertEquals(75, PaceUpLifestyleIntelligence.computeHabitConsistencyPct(3, 4))
    }

    @Test
    fun `smart goal suggestion adapts to activity and experience level`() {
        val lowStepCtx = PaceUpUserContext(2500, 10000, 1500, 2000, 60f, 1500, 2500, 2, 4, 1)
        val stepGoal = PaceUpLifestyleIntelligence.suggestNextGoal(lowStepCtx, PaceUpExperienceLevel.BEGINNER)
        assertEquals("Activity", stepGoal.category)
        assertEquals(6000, stepGoal.targetValue)

        val activeCtx = lowStepCtx.copy(todaySteps = 9000, waterMl = 2600)
        val trainGoal = PaceUpLifestyleIntelligence.suggestNextGoal(activeCtx, PaceUpExperienceLevel.ADVANCED)
        assertEquals("Training", trainGoal.category)
        assertEquals(5, trainGoal.targetValue)
        assertTrue(trainGoal.reason.contains("advanced"))
    }
}
