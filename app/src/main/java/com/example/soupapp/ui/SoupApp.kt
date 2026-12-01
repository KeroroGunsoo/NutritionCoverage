package com.example.soupapp.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

private enum class Tab(val label: String) {
    INGREDIENTS("Ingredients"),
    SOUP("My soup"),
}

@Composable
fun SoupApp(viewModel: SoupViewModel = viewModel()) {
    var selected by remember { mutableStateOf(Tab.INGREDIENTS) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    Tab.INGREDIENTS -> Icons.Filled.Restaurant
                                    Tab.SOUP -> Icons.Filled.List
                                },
                                contentDescription = tab.label,
                            )
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        when (selected) {
            Tab.INGREDIENTS -> IngredientsScreen(viewModel, Modifier.padding(innerPadding))
            Tab.SOUP -> SoupScreen(viewModel, Modifier.padding(innerPadding))
        }
    }
}
