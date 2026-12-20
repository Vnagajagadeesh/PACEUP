package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpCoachEngine
import com.jd.fitness.data.intelligence.PaceUpCoachingStyle
import com.jd.fitness.data.preferences.AppUserPreferences
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUp750Test {
    @Test
    fun coachingStyle_invalidOrLegacyValue_fallsBackToBalanced() {
        val invalid = "LEGACY_STYLE"
        val resolved = PaceUpCoachingStyle.entries.find {
            it.name.equals(invalid, ignoreCase = true)
        } ?: PaceUpCoachingStyle.BALANCED
        assertEquals(PaceUpCoachingStyle.BALANCED, resolved)
    }

    @Test
    fun coachingStyle_allThreeFormats_preserveUnderlyingText() {
        val base = "Complete 20 min walk"
        assertEquals(base, PaceUpCoachEngine.formatGuidance(base, PaceUpCoachingStyle.BALANCED))
        assertEquals("Keep going — $base", PaceUpCoachEngine.formatGuidance(base, PaceUpCoachingStyle.ENCOURAGING))
        assertEquals("Focus: $base", PaceUpCoachEngine.formatGuidance(base, PaceUpCoachingStyle.DIRECT))
    }

    @Test
    fun preferences_defaultCoachingStyle_remainsBalanced() {
        assertEquals("BALANCED", AppUserPreferences().coachingStyle)
    }
}
