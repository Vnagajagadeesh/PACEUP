package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpGoalStatus
import com.jd.fitness.data.intelligence.PaceUpLifestyleIntelligence
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUp690Test {

    @Test
    fun `classifyGoalStatus distinguishes active, paused, completed, and overdue`() {
        assertEquals(PaceUpGoalStatus.PAUSED, PaceUpLifestyleIntelligence.classifyGoalStatus(50, 100, isPaused = true, isOverdue = true))
        assertEquals(PaceUpGoalStatus.COMPLETED, PaceUpLifestyleIntelligence.classifyGoalStatus(100, 100, isPaused = false, isOverdue = true))
        assertEquals(PaceUpGoalStatus.OVERDUE, PaceUpLifestyleIntelligence.classifyGoalStatus(40, 100, isPaused = false, isOverdue = true))
        assertEquals(PaceUpGoalStatus.ACTIVE, PaceUpLifestyleIntelligence.classifyGoalStatus(40, 100, isPaused = false, isOverdue = false))
    }
}
