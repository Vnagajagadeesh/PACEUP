package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpCoachEngine
import com.jd.fitness.data.intelligence.PaceUpExperienceLevel
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp600Test {

    @Test
    fun `weekly training plan adapts to experience level and recovery`() {
        val beginner = PaceUpCoachEngine.buildWeeklyTrainingPlan(PaceUpExperienceLevel.BEGINNER, 1, 80)
        assertTrue(beginner.contains("2 of 3 beginner sessions remaining"))

        val advancedDone = PaceUpCoachEngine.buildWeeklyTrainingPlan(PaceUpExperienceLevel.ADVANCED, 5, 85)
        assertTrue(advancedDone.contains("achieved"))

        val lowRecovery = PaceUpCoachEngine.buildWeeklyTrainingPlan(PaceUpExperienceLevel.INTERMEDIATE, 2, 35)
        assertTrue(lowRecovery.contains("Recovery-first"))
    }
}
