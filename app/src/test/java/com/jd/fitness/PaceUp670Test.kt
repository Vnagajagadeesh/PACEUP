package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpLifestyleIntelligence
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUp670Test {

    @Test
    fun `goal progress evaluates milestones and paused or zero-target states`() {
        val zero = PaceUpLifestyleIntelligence.evaluateGoalProgress(100, 0)
        assertEquals("No target", zero.statusLabel)
        assertEquals(0, zero.milestoneReached)

        val m50 = PaceUpLifestyleIntelligence.evaluateGoalProgress(5000, 10000)
        assertEquals(50, m50.completionPct)
        assertEquals(50, m50.milestoneReached)
        assertEquals(5000, m50.remainingValue)
        assertEquals("In Progress", m50.statusLabel)

        val paused = PaceUpLifestyleIntelligence.evaluateGoalProgress(7500, 10000, isPaused = true)
        assertEquals(75, paused.milestoneReached)
        assertEquals("Paused", paused.statusLabel)

        val done = PaceUpLifestyleIntelligence.evaluateGoalProgress(12000, 10000)
        assertEquals(100, done.completionPct)
        assertEquals(100, done.milestoneReached)
        assertEquals(0, done.remainingValue)
        assertEquals("Completed", done.statusLabel)
    }
}
