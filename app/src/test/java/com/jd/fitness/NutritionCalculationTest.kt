package com.jd.fitness

import com.jd.fitness.data.local.entity.FoodEntryEntity
import com.jd.fitness.data.local.entity.WaterLogEntity
import com.jd.fitness.ui.screens.nutrition.NutritionCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculationTest {

    @Test
    fun testDailyMacroSummaryExcludesDeletedAndTracksEstimates() {
        val entries = listOf(
            FoodEntryEntity(id = 1, date = "2026-12-07", name = "Oats", calories = 350, proteinGrams = 14f, carbsGrams = 55f, fatGrams = 7f, isEstimated = false),
            FoodEntryEntity(id = 2, date = "2026-12-07", name = "Homemade Bowl", calories = 600, proteinGrams = 40f, carbsGrams = 60f, fatGrams = 18f, isEstimated = true),
            FoodEntryEntity(id = 3, date = "2026-12-07", name = "Deleted Snack", calories = 999, proteinGrams = 99f, isDeleted = true)
        )
        val summary = NutritionCalculator.summarizeDay(entries)
        assertEquals(950, summary.totalCalories)
        assertEquals(54f, summary.totalProteinGrams, 0.01f)
        assertEquals(115f, summary.totalCarbsGrams, 0.01f)
        assertEquals(25f, summary.totalFatGrams, 0.01f)
        assertEquals(1, summary.estimatedEntriesCount)
        assertEquals(1, summary.verifiedEntriesCount)
    }

    @Test
    fun testWaterIntakeTotalsAndUnitFormatting() {
        val logs = listOf(
            WaterLogEntity(id = 1, date = "2026-12-07", amountMl = 500),
            WaterLogEntity(id = 2, date = "2026-12-07", amountMl = 750),
            WaterLogEntity(id = 3, date = "2026-12-07", amountMl = 300, isDeleted = true)
        )
        val total = NutritionCalculator.summarizeWaterMl(logs)
        assertEquals(1250, total)
        assertEquals("1.25 L", NutritionCalculator.formatWaterDisplay(total, isImperial = false))
        assertTrue(NutritionCalculator.formatWaterDisplay(total, isImperial = true).contains("fl oz"))
    }
}
