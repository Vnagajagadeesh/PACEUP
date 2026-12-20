package com.jd.fitness

import androidx.compose.ui.graphics.Color
import com.jd.fitness.ui.components.PaceUpThemePalette
import com.jd.fitness.ui.theme.colorSchemeForPalette
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUpThemeMappingTest {
    @Test
    fun colorSchemeForPalette_amoledUsesTrueBlackBackground() {
        val scheme = colorSchemeForPalette(PaceUpThemePalette.AMOLED)
        assertEquals(Color.Black, scheme.background)
    }

    @Test
    fun colorSchemeForPalette_allNinePalettesUseDistinctPrimaryColors() {
        val primaries = PaceUpThemePalette.entries.map { colorSchemeForPalette(it).primary }.toSet()
        assertEquals(9, primaries.size)
    }
}
