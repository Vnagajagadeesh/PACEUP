package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpAdventureEngine
import com.jd.fitness.data.intelligence.PaceUpCompanionMood
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp1100Test {
    @Test
    fun adventureEngine_emptyActivity_startsAtLevelOneWelcoming() {
        val snapshot = DashboardUiState().buildEcosystemSnapshot()
        val progress = PaceUpAdventureEngine.computeProgress(snapshot)
        assertEquals(1, progress.level)
        assertEquals(PaceUpCompanionMood.WELCOMING, progress.mood)
        assertEquals("Sunlit Meadow", progress.worldTitle)
    }

    @Test
    fun adventureEngine_activeDay_earnsXpAndAdvancesMood() {
        val snapshot = DashboardUiState(todaySteps = 9000).buildEcosystemSnapshot()
        val progress = PaceUpAdventureEngine.computeProgress(snapshot)
        assertTrue(progress.xp > 0)
        assertTrue(progress.mood != PaceUpCompanionMood.WELCOMING)
    }
}
