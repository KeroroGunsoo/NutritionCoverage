package com.example.soupapp.data

import com.example.soupapp.nutrition.Nutrients

data class Ingredient(
    val id: String,
    val name: String,
    val category: String,
    val nutrientsPer100g: Nutrients,
) {
    fun nutrientsFor(grams: Double): Nutrients = nutrientsPer100g * (grams / 100.0)
}
