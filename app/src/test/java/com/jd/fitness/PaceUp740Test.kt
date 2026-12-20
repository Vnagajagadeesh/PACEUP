package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpCoachEngine
import com.jd.fitness.data.intelligence.PaceUpCoachingStyle
import com.jd.fitness.data.preferences.AppUserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp740Test {
    @Test
    fun preferences_defaultCoachingStyle_isBalanced() {
        val prefs = AppUserPreferences()
        assertEquals("BALANCED", prefs.coachingStyle)
    }

    @Test
    fun coachEngine_formatGuidance_adaptsToStyleAndGoal() {
        val base = "Walk 3000 more steps"
        val balanced = PaceUpCoachEngine.formatGuidance(base, PaceUpCoachingStyle.BALANCED, "Fat Loss")
        val encouraging = PaceUpCoachEngine.formatGuidance(base, PaceUpCoachingStyle.ENCOURAGING, "Fat Loss")
        val direct = PaceUpCoachEngine.formatGuidance(base, PaceUpCoachingStyle.DIRECT, "")

        assertEquals("[Fat Loss] Walk 3000 more steps", balanced)
        assertTrue(encouraging.startsWith("[Fat Loss] Keep going"))
        assertEquals("Focus: Walk 3000 more steps", direct)
    }
}
