package com.aurora.calculator.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ToolItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
    val tag: String
)

@Composable
fun ToolsScreen(onNavigate: (String) -> Unit) {
    val tools = listOf(
        ToolItem("Scientific", "Trigonometry, powers, logarithms and constants", Icons.Rounded.Functions, AppRoutes.SCIENTIFIC, "ADVANCED MATH"),
        ToolItem("Graphing", "Plot functions, zoom and inspect coordinates", Icons.Rounded.AutoGraph, AppRoutes.GRAPH, "VISUAL MATH"),
        ToolItem("Programmer", "Binary, octal, decimal, hex and bitwise tools", Icons.Rounded.Memory, AppRoutes.PROGRAMMER, "NUMBER SYSTEMS"),
        ToolItem("Unit converter", "Convert 14 offline measurement categories", Icons.Rounded.SwapHoriz, AppRoutes.CONVERTER, "CONVERSIONS"),
        ToolItem("Financial tools", "GST, EMI, discount, tip and more", Icons.Rounded.Calculate, AppRoutes.FINANCIAL, "EVERYDAY FINANCE"),
        ToolItem("Currency", "Live exchange rates require a configured provider", Icons.Rounded.CurrencyExchange, AppRoutes.CURRENCY, "EXCHANGE RATES"),
        ToolItem("Favorites", "Your saved calculations, ready when you need them", Icons.Rounded.Tune, AppRoutes.FAVORITES, "YOUR WORKSPACE"),
        ToolItem("About AURORA", "Product information and app version", Icons.Rounded.Functions, AppRoutes.ABOUT, "THE APP")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 14.dp)) {
            Text(
                text = "Explore tools",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "One calm workspace for everyday and advanced math.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(16.dp))
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    text = "8 TOOLS  ·  READY TO EXPLORE",
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 148.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tools) { item ->
                ToolFeatureCard(item = item, onClick = { onNavigate(item.route) })
            }
        }
    }
}

@Composable
private fun ToolFeatureCard(item: ToolItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp).size(25.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = item.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = item.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
