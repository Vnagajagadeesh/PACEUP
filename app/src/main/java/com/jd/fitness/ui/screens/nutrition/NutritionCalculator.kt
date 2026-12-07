package com.jd.fitness.ui.screens.nutrition

import com.jd.fitness.data.local.entity.FoodEntryEntity
import com.jd.fitness.data.local.entity.WaterLogEntity

data class NutritionDailySummary(
    val totalCalories: Int,
    val totalProteinGrams: Float,
    val totalCarbsGrams: Float,
    val totalFatGrams: Float,
    val estimatedEntriesCount: Int,
    val verifiedEntriesCount: Int
)

object NutritionCalculator {

    fun summarizeDay(entries: List<FoodEntryEntity>): NutritionDailySummary {
        val active = entries.filter { !it.isDeleted }
        return NutritionDailySummary(
            totalCalories = active.sumOf { it.calories.coerceAtLeast(0) },
            totalProteinGrams = active.sumOf { it.proteinGrams.toDouble().coerceAtLeast(0.0) }.toFloat(),
            totalCarbsGrams = active.sumOf { it.carbsGrams.toDouble().coerceAtLeast(0.0) }.toFloat(),
            totalFatGrams = active.sumOf { it.fatGrams.toDouble().coerceAtLeast(0.0) }.toFloat(),
            estimatedEntriesCount = active.count { it.isEstimated },
            verifiedEntriesCount = active.count { !it.isEstimated }
        )
    }

    fun summarizeWaterMl(logs: List<WaterLogEntity>): Int {
        return logs.filter { !it.isDeleted }.sumOf { it.amountMl.coerceAtLeast(0) }
    }

    fun formatWaterDisplay(totalMl: Int, isImperial: Boolean): String {
        return if (isImperial) {
            val oz = totalMl * 0.033814
            String.format(java.util.Locale.US, "%.0f fl oz", oz)
        } else {
            String.format(java.util.Locale.US, "%.2f L", totalMl / 1000.0)
        }
    }
}
