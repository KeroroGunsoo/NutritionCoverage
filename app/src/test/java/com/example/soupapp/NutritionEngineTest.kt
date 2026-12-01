package com.example.soupapp

import com.example.soupapp.data.IngredientCatalog
import com.example.soupapp.nutrition.Nutrient
import com.example.soupapp.nutrition.NutritionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class NutritionEngineTest {

    private fun entries(vararg pairs: Pair<String, Double>) =
        NutritionEngine.entries(pairs.toMap(), IngredientCatalog.byId)

    @Test
    fun `100 g of an ingredient returns exactly its per-100g values`() {
        val totals = NutritionEngine.totalNutrients(entries("onion" to 100.0))
        assertEquals(40.0, totals.kcal, 1e-9)
        assertEquals(1.1, totals.proteinG, 1e-9)
        assertEquals(4.0, totals.sodiumMg, 1e-9)
        assertEquals(146.0, totals.potassiumMg, 1e-9)
    }

    @Test
    fun `nutrient amounts scale linearly with grams`() {
        val totals = NutritionEngine.totalNutrients(entries("carrot" to 250.0))
        val per100 = IngredientCatalog.byId.getValue("carrot").nutrientsPer100g
        assertEquals(per100.kcal * 2.5, totals.kcal, 1e-9)
        assertEquals(per100.vitAMcg * 2.5, totals.vitAMcg, 1e-9)
    }

    @Test
    fun `totals add up across ingredients`() {
        val totals = NutritionEngine.totalNutrients(
            entries("onion" to 100.0, "olive_oil" to 10.0),
        )
        assertEquals(40.0 + 88.4, totals.kcal, 1e-9)
        assertEquals(0.1 + 10.0, totals.fatG, 1e-9)
        assertEquals(110.0, NutritionEngine.totalGrams(entries("onion" to 100.0, "olive_oil" to 10.0)), 1e-9)
    }

    @Test
    fun `coverage percent is amount over daily value`() {
        val gramsOil = 2000.0 / 884.0 * 100.0
        val coverage = NutritionEngine.coverage(entries("olive_oil" to gramsOil))
        val energy = coverage.first { it.nutrient == Nutrient.ENERGY }
        assertEquals(2000.0, energy.amount, 1e-6)
        assertEquals(100.0, energy.percentDv, 1e-6)

        val vitC = coverage.first { it.nutrient == Nutrient.VITAMIN_C }
        val spinach = NutritionEngine.coverage(entries("spinach" to 100.0))
            .first { it.nutrient == Nutrient.VITAMIN_C }
        assertEquals(2.9 / 90.0 * 100.0, spinach.percentDv, 1e-9)
        assertEquals(0.0, vitC.percentDv, 1e-9)
    }

    @Test
    fun `entries with zero or negative grams are ignored`() {
        val result = entries("onion" to 0.0, "carrot" to 100.0)
        assertEquals(1, result.size)
        assertEquals("carrot", result.single().ingredient.id)
    }

    @Test
    fun `unknown ingredient id throws`() {
        try {
            entries("not_an_ingredient" to 100.0)
            fail("expected an exception for unknown id")
        } catch (expected: Exception) {
            assertTrue(expected is NoSuchElementException || expected is IllegalArgumentException)
        }
    }

    @Test
    fun `empty soup has zero coverage everywhere`() {
        val coverage = NutritionEngine.coverage(emptyList())
        assertEquals(Nutrient.entries.size, coverage.size)
        assertTrue(coverage.all { it.amount == 0.0 && it.percentDv == 0.0 })
    }
}
