package com.jd.fitness

import com.jd.fitness.ui.components.PaceUpThemePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp820Test {
    @Test
    fun themePalettes_containsAllNineDistinctThemes() {
        val palettes = PaceUpThemePalette.entries
        assertEquals(9, palettes.size)
        assertTrue(palettes.map { it.displayName }.toSet().size == 9)
    }
}
