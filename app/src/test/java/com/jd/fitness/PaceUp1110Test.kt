package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpAdventureWorld
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUp1110Test {
    @Test
    fun adventureWorlds_containsAllNineEnvironmentsAndRoutes() {
        assertEquals(9, PaceUpAdventureWorld.entries.size)
        assertEquals(PaceUpAdventureWorld.TRAINING_WORLD, PaceUpAdventureWorld.forRoute("workout"))
        assertEquals(PaceUpAdventureWorld.NUTRITION_GARDEN, PaceUpAdventureWorld.forRoute("nutrition"))
        assertEquals(PaceUpAdventureWorld.RECOVERY_FOREST, PaceUpAdventureWorld.forRoute("recovery"))
        assertEquals(PaceUpAdventureWorld.COMPANION_CAMP, PaceUpAdventureWorld.forRoute("coach"))
        assertEquals(PaceUpAdventureWorld.ADVENTURE_HOME, PaceUpAdventureWorld.forRoute("dashboard"))
    }
}
