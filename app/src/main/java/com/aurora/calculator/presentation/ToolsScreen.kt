package com.aurora.calculator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class ToolItem(val title: String, val description: String, val icon: ImageVector, val route: String)

@Composable
fun ToolsScreen(onNavigate: (String) -> Unit) {
    val tools = listOf(
        ToolItem("Scientific", "Trigonometry, powers, logarithms and constants", Icons.Rounded.Functions, AppRoutes.SCIENTIFIC),
        ToolItem("Graphing", "Plot functions, zoom and inspect coordinates", Icons.Rounded.AutoGraph, AppRoutes.GRAPH),
        ToolItem("Programmer", "Binary, octal, decimal, hex and bitwise tools", Icons.Rounded.Memory, AppRoutes.PROGRAMMER),
        ToolItem("Unit converter", "Convert 14 offline measurement categories", Icons.Rounded.SwapHoriz, AppRoutes.CONVERTER),
        ToolItem("Financial tools", "GST, EMI, discount, tip and more", Icons.Rounded.Calculate, AppRoutes.FINANCIAL),
        ToolItem("Currency", "Live exchange rates require a configured provider", Icons.Rounded.CurrencyExchange, AppRoutes.CURRENCY)
    )
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader("Explore tools", "One calm workspace for everyday and advanced math")
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(tools) { item ->
                ToolTile(item.title, item.description, item.icon, onClick = { onNavigate(item.route) })
            }
            item {
                ToolTile("Favorites", "Your saved calculations", Icons.Rounded.Tune, onClick = { onNavigate(AppRoutes.FAVORITES) })
            }
            item {
                ToolTile("About AURORA", "Product information and version", Icons.Rounded.Functions, onClick = { onNavigate(AppRoutes.ABOUT) })
            }
        }
    }
}
