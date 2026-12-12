package com.jd.fitness

import com.jd.fitness.data.health.StepCounterEngine
import com.jd.fitness.data.health.StepCounterState
import com.jd.fitness.data.health.StepDataSource
import com.jd.fitness.data.preferences.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp520CoreTest {

    @Test
    fun `cumulative step counter calculates daily delta accurately`() {
        var state = StepCounterState(date = "2026-12-11")
        state = StepCounterEngine.processCumulativeReading(state, 1000f, "2026-12-11")
        assertEquals(0, state.accumulatedSteps)

        state = StepCounterEngine.processCumulativeReading(state, 1450f, "2026-12-11")
        assertEquals(450, state.accumulatedSteps)
    }

    @Test
    fun `daily boundary resets accumulated steps`() {
        var state = StepCounterState(
            date = "2026-12-10",
            baselineCumulative = 1000f,
            lastCumulative = 3500f,
            accumulatedSteps = 2500
        )
        state = StepCounterEngine.processCumulativeReading(state, 3550f, "2026-12-11")
        assertEquals("2026-12-11", state.date)
        assertEquals(0, state.accumulatedSteps)
        assertEquals(3550f, state.baselineCumulative)
    }

    @Test
    fun `reboot or sensor reset preserves prior steps and adds post-reboot steps`() {
        var state = StepCounterState(
            date = "2026-12-11",
            baselineCumulative = 5000f,
            lastCumulative = 7000f,
            accumulatedSteps = 2000
        )
        // Sensor resets to 0 after reboot and counts 120 steps
        state = StepCounterEngine.processCumulativeReading(state, 120f, "2026-12-11")
        assertEquals(2120, state.accumulatedSteps)
        assertEquals(120f, state.lastCumulative)
    }

    @Test
    fun `reconcileStepSources avoids double counting`() {
        val (steps, source) = StepCounterEngine.reconcileStepSources(
            sensorSteps = 4200,
            healthConnectSteps = 4500,
            sensorAvailable = true
        )
        assertEquals(4500, steps)
        assertEquals(StepDataSource.HEALTH_CONNECT, source)
    }

    @Test
    fun `reconcileStepSources reports unavailable when no sensor and no health connect`() {
        val (steps, source) = StepCounterEngine.reconcileStepSources(
            sensorSteps = 0,
            healthConnectSteps = 0,
            sensorAvailable = false
        )
        assertEquals(0, steps)
        assertEquals(StepDataSource.UNAVAILABLE, source)
    }

    @Test
    fun `all seven themes are selectable alongside system default`() {
        val selectable = ThemeMode.entries.filter { it.isSelectable }
        assertTrue(selectable.contains(ThemeMode.MINIMALISTIC))
        assertTrue(selectable.contains(ThemeMode.DARK_PREMIUM))
        assertTrue(selectable.contains(ThemeMode.LIGHT_MODERN))
        assertTrue(selectable.contains(ThemeMode.AMOLED_BLACK))
        assertTrue(selectable.contains(ThemeMode.NATURE_WELLNESS))
        assertTrue(selectable.contains(ThemeMode.VIBRANT_FITNESS))
        assertTrue(selectable.contains(ThemeMode.ELEGANT_PREMIUM))
        assertTrue(selectable.contains(ThemeMode.SYSTEM))
    }
}
