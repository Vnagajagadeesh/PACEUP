package com.jd.fitness

import com.jd.fitness.data.preferences.AppUserPreferences
import com.jd.fitness.ui.components.PaceUpThemePalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PaceUpThemePersistenceTest {
    @Test
    fun preferences_defaultThemePalette_isLight() {
        assertEquals("LIGHT", AppUserPreferences().themePalette)
    }

    @Test
    fun allThemePalettes_resolveByName() {
        PaceUpThemePalette.entries.forEach { palette ->
            val resolved = PaceUpThemePalette.entries.find {
                it.name.equals(palette.name, ignoreCase = true)
            }
            assertNotNull(resolved)
            assertEquals(palette, resolved)
        }
    }
}
