package com.example.soupapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.soupapp.data.Ingredient

@Composable
fun IngredientsScreen(viewModel: SoupViewModel, modifier: Modifier = Modifier) {
    val ingredients by viewModel.visibleIngredients
    var dialogIngredient by remember { mutableStateOf<Ingredient?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = viewModel.query.value,
            onValueChange = { viewModel.query.value = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            label = { Text("Search ingredients") },
            singleLine = true,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(ingredients, key = { it.id }) { ingredient ->
                IngredientCard(
                    ingredient = ingredient,
                    amountInSoup = viewModel.gramsById[ingredient.id] ?: 0.0,
                    onAdd100g = { viewModel.add100g(ingredient.id) },
                    onClick = { dialogIngredient = ingredient },
                )
            }
        }
    }

    dialogIngredient?.let { ingredient ->
        AmountDialog(
            ingredient = ingredient,
            initial = viewModel.gramsById[ingredient.id] ?: 100.0,
            onDismiss = { dialogIngredient = null },
            onConfirm = { grams ->
                viewModel.setAmount(ingredient.id, grams)
                dialogIngredient = null
            },
        )
    }
}

@Composable
private fun IngredientCard(
    ingredient: Ingredient,
    amountInSoup: Double,
    onAdd100g: () -> Unit,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(ingredient.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${ingredient.category} · ${ingredient.nutrientsPer100g.kcal.toInt()} kcal / 100 g",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (amountInSoup > 0.0) {
                    Text(
                        text = "In soup: ${amountInSoup.toInt()} g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            IconButton(onClick = onAdd100g) {
                Icon(Icons.Filled.Add, contentDescription = "Add 100 g")
            }
        }
    }
}

@Composable
private fun AmountDialog(
    ingredient: Ingredient,
    initial: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
) {
    var grams by remember { mutableStateOf(initial.coerceIn(10.0, 600.0)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ingredient.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${grams.toInt()} g", style = MaterialTheme.typography.headlineSmall)
                Slider(
                    value = grams.toFloat(),
                    onValueChange = { grams = it.toDouble() },
                    valueRange = 10f..600f,
                    steps = 58,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(50, 100, 200, 300, 500).forEach { preset ->
                        AssistChip(
                            onClick = { grams = preset.toDouble() },
                            label = { Text("${preset} g") },
                        )
                    }
                }
                val n = ingredient.nutrientsFor(grams)
                Text(
                    text = "${n.kcal.toInt()} kcal · ${"%.1f".format(n.proteinG)} g protein in this amount",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(grams) }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
