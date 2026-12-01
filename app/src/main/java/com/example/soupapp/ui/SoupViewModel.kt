package com.example.soupapp.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.ViewModel
import com.example.soupapp.data.IngredientCatalog
import com.example.soupapp.data.SoupEntry
import com.example.soupapp.nutrition.NutrientCoverage
import com.example.soupapp.nutrition.NutritionEngine

class SoupViewModel : ViewModel() {

    val gramsById: SnapshotStateMap<String, Double> = mutableStateMapOf()

    val query = mutableStateOf("")

    val servingsText = mutableStateOf("4")

    val visibleIngredients = derivedStateOf {
        val q = query.value.trim().lowercase()
        if (q.isEmpty()) {
            IngredientCatalog.all
        } else {
            IngredientCatalog.all.filter {
                it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
            }
        }
    }

    val entries = derivedStateOf {
        NutritionEngine.entries(gramsById.toMap(), IngredientCatalog.byId)
    }

    val totalGrams = derivedStateOf { NutritionEngine.totalGrams(entries.value) }

    val coverage: State<List<NutrientCoverage>> = derivedStateOf {
        NutritionEngine.coverage(entries.value)
    }

    val servings = derivedStateOf {
        servingsText.value.toIntOrNull()?.coerceAtLeast(1) ?: 1
    }

    fun add100g(id: String) {
        gramsById[id] = (gramsById[id] ?: 0.0) + 100.0
    }

    fun setAmount(id: String, grams: Double) {
        if (grams <= 0.0) gramsById.remove(id) else gramsById[id] = grams
    }

    fun remove(id: String) {
        gramsById.remove(id)
    }

    fun clear() {
        gramsById.clear()
    }
}
