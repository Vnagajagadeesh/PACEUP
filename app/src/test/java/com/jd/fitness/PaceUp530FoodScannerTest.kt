package com.jd.fitness

import com.jd.fitness.data.nutrition.FoodAnalysisParser
import com.jd.fitness.data.nutrition.FoodScanOutcome
import com.jd.fitness.data.nutrition.ScannedFoodItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp530FoodScannerTest {

    @Test
    fun `parses multi-item Indian meal response accurately`() {
        val json = """
            {
              "items": [
                {
                  "name": "Idli",
                  "quantity": 2,
                  "unit": "pieces",
                  "calories": 116,
                  "protein_g": 4.0,
                  "carbs_g": 24.0,
                  "fat_g": 0.4,
                  "confidence": 0.92,
                  "data_source": "IFCT / AI Estimate"
                },
                {
                  "name": "Sambar",
                  "quantity": 1,
                  "unit": "bowl",
                  "calories": 130,
                  "protein_g": 5.5,
                  "carbs_g": 18.0,
                  "fat_g": 3.5,
                  "confidence": 0.85,
                  "uncertainty_note": "Oil quantity estimated"
                }
              ]
            }
        """.trimIndent()

        val outcome = FoodAnalysisParser.parseResponse(json)
        assertTrue(outcome is FoodScanOutcome.Success)
        val result = (outcome as FoodScanOutcome.Success).result
        assertEquals(2, result.items.size)
        assertEquals("Idli", result.items[0].name)
        assertEquals(246, result.totalCalories)
    }

    @Test
    fun `portion size change recalculates item calories and macros`() {
        val item = ScannedFoodItem(
            id = "1",
            name = "Masala Dosa",
            quantity = 1f,
            unit = "dosa",
            baseCalories = 350,
            baseProteinG = 7f,
            baseCarbsG = 52f,
            baseFatG = 12f
        )
        val doubled = item.copy(quantity = 2f)
        assertEquals(700, doubled.scaledCalories)
        assertEquals(14f, doubled.scaledProteinG, 0.01f)
        assertEquals(104f, doubled.scaledCarbsG, 0.01f)
        assertEquals(24f, doubled.scaledFatG, 0.01f)
    }

    @Test
    fun `invalid or empty AI response returns Error`() {
        val outcome1 = FoodAnalysisParser.parseResponse("not-json")
        assertTrue(outcome1 is FoodScanOutcome.Error)

        val outcome2 = FoodAnalysisParser.parseResponse("""{"items": []}""")
        assertTrue(outcome2 is FoodScanOutcome.Error)
    }
}
