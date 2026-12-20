package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpNutritionIntelligence
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp630Test {

    @Test
    fun `smart meal suggestions respect remaining calories and vegetarian filter`() {
        val vegMeals = PaceUpNutritionIntelligence.suggestMeals(remainingCalories = 800, proteinGapG = 25f, vegetarianOnly = true)
        assertTrue(vegMeals.isNotEmpty())
        assertTrue(vegMeals.none { it.title.contains("Egg", ignoreCase = true) })

        val zeroRemaining = PaceUpNutritionIntelligence.suggestMeals(remainingCalories = 0, proteinGapG = 20f)
        assertTrue(zeroRemaining.isEmpty())
    }
}
