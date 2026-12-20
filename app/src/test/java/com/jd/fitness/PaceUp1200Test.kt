package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpAdventureEngine
import com.jd.fitness.data.intelligence.PaceUpAdventureWorld
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp1200Test {
    @Test
    fun adventureWorld1200_integratesProgressAndWorlds() {
        val snapshot = DashboardUiState(todaySteps = 5000).buildEcosystemSnapshot()
        val progress = PaceUpAdventureEngine.computeProgress(snapshot)
        assertTrue(progress.xp > 0)
        assertEquals(PaceUpAdventureWorld.ADVENTURE_HOME, PaceUpAdventureWorld.forRoute("dashboard"))
    }
}
