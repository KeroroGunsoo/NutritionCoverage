package com.example.soupapp.nutrition

import com.example.soupapp.data.Ingredient
import com.example.soupapp.data.SoupEntry

data class NutrientCoverage(
    val nutrient: Nutrient,
    val amount: Double,
    val percentDv: Double,
)

object NutritionEngine {

    fun entries(
        gramsById: Map<String, Double>,
        catalogById: Map<String, Ingredient>,
    ): List<SoupEntry> = gramsById
        .filter { (_, grams) -> grams > 0.0 }
        .map { (id, grams) ->
            SoupEntry(catalogById.getValue(id), grams)
        }
        .sortedByDescending { it.grams }

    fun totalGrams(entries: List<SoupEntry>): Double = entries.sumOf { it.grams }

    fun totalNutrients(entries: List<SoupEntry>): Nutrients = entries.fold(Nutrients()) { acc, entry ->
        acc + entry.ingredient.nutrientsFor(entry.grams)
    }

    fun coverage(entries: List<SoupEntry>): List<NutrientCoverage> {
        val totals = totalNutrients(entries)
        return Nutrient.entries.map { nutrient ->
            NutrientCoverage(
                nutrient = nutrient,
                amount = nutrient.amountOf(totals),
                percentDv = nutrient.percentDv(totals),
            )
        }
    }
}
