package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpAdventureWorld
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUp1300Test {
    @Test
    fun allNineAdventureWorlds_haveDistinctTitlesAndSubtitles() {
        val worlds = PaceUpAdventureWorld.entries
        assertEquals(9, worlds.size)
        assertEquals(9, worlds.map { it.title }.toSet().size)
        assertEquals(9, worlds.map { it.subtitle }.toSet().size)
    }
}
