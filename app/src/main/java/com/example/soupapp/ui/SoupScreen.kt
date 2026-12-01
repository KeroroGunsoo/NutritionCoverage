package com.example.soupapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.soupapp.data.SoupEntry
import com.example.soupapp.nutrition.NutrientCoverage

@Composable
fun SoupScreen(viewModel: SoupViewModel, modifier: Modifier = Modifier) {
    val entries by viewModel.entries
    val coverage by viewModel.coverage
    val totalGrams by viewModel.totalGrams
    val servings by viewModel.servings

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SummaryCard(
                totalGrams = totalGrams,
                servingsText = viewModel.servingsText.value,
                onServingsChange = { viewModel.servingsText.value = it },
                onClear = { viewModel.clear() },
                hasEntries = entries.isNotEmpty(),
            )
        }
        if (entries.isEmpty()) {
            item {
                Text(
                    text = "No ingredients yet. Add some from the Ingredients tab.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(entries, key = { it.ingredient.id }) { entry ->
            EntryRow(
                entry = entry,
                onGramsChange = { viewModel.setAmount(entry.ingredient.id, it) },
                onRemove = { viewModel.remove(entry.ingredient.id) },
            )
        }
        item {
            CoverageCard(coverage = coverage, servings = servings)
        }
    }
}

@Composable
private fun SummaryCard(
    totalGrams: Double,
    servingsText: String,
    onServingsChange: (String) -> Unit,
    onClear: () -> Unit,
    hasEntries: Boolean,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("My soup", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Total weight: ${totalGrams.toInt()} g",
                style = MaterialTheme.typography.bodyLarge,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Servings:", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = servingsText,
                    onValueChange = onServingsChange,
                    modifier = Modifier
                        .width(90.dp)
                        .padding(horizontal = 8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                if (hasEntries) {
                    TextButton(onClick = onClear) { Text("Clear all") }
                }
            }
        }
    }
}

@Composable
private fun EntryRow(
    entry: SoupEntry,
    onGramsChange: (Double) -> Unit,
    onRemove: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.ingredient.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${entry.ingredient.nutrientsFor(entry.grams).kcal.toInt()} kcal in soup",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedTextField(
                value = entry.grams.toInt().toString(),
                onValueChange = { onGramsChange(it.toDoubleOrNull() ?: 0.0) },
                modifier = Modifier.width(90.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                suffix = { Text("g") },
            )
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove")
            }
        }
    }
}

@Composable
private fun CoverageCard(coverage: List<NutrientCoverage>, servings: Int) {
    val scheme = MaterialTheme.colorScheme
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Nutritional coverage of the whole pot", style = MaterialTheme.typography.titleMedium)
            coverage.forEachIndexed { index, c ->
                if (index > 0) HorizontalDivider()
                CoverageRow(c, servings, scheme.primary)
            }
        }
    }
}

@Composable
private fun CoverageRow(c: NutrientCoverage, servings: Int, primary: Color) {
    val barColor = when {
        c.percentDv >= 150.0 -> Color(0xFFD32F2F)
        c.percentDv >= 100.0 -> Color(0xFFF57C00)
        else -> primary
    }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(c.nutrient.displayName, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${c.nutrient.format(c.amount)} · ${c.nutrient.formatPercent(c.percentDv)}",
                style = MaterialTheme.typography.bodyMedium,
                color = barColor,
            )
        }
        LinearProgressIndicator(
            progress = { (c.percentDv / 200.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            color = barColor,
        )
        val perServing = c.amount / servings
        Text(
            text = "Per bowl (1/$servings): ${c.nutrient.format(perServing)} · " +
                c.nutrient.formatPercent(c.percentDv / servings),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
