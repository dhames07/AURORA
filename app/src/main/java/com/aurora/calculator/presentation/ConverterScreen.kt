package com.aurora.calculator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.calculator.domain.converter.UnitConverter

@Composable
fun ConverterScreen(onBack: () -> Unit) {
    var category by remember { mutableStateOf(UnitConverter.Category.LENGTH) }
    var amount by remember { mutableStateOf("1") }
    var fromId by remember { mutableStateOf("m") }
    var toId by remember { mutableStateOf("km") }
    var search by remember { mutableStateOf("") }
    val units = UnitConverter.units(category)
    val from = units.firstOrNull { it.id == fromId } ?: units.first()
    val to = units.firstOrNull { it.id == toId } ?: units.getOrElse(1) { units.first() }
    val result = remember(amount, category, fromId, toId) {
        runCatching { UnitConverter.convert(amount.toDouble(), category, from.id, to.id) }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Unit converter", "Fast, accurate conversions — fully offline", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Eyebrow("Category")
            CategoryPicker(category, onSelect = { selected ->
                category = selected
                fromId = UnitConverter.units(selected).first().id
                toId = UnitConverter.units(selected).getOrElse(1) { UnitConverter.units(selected).first() }.id
                search = ""
            })
            AuroraCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = search, onValueChange = { search = it },
                        label = { Text("Search units (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    OutlinedTextField(
                        value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' || c == '-' }.take(24) },
                        label = { Text("Value") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    UnitPicker("From", from.label, units, search) { fromId = it }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        TextButton(onClick = { val old = fromId; fromId = toId; toId = old }) {
                            androidx.compose.material3.Icon(Icons.Rounded.SwapVert, contentDescription = null)
                            Text("  Swap units")
                        }
                    }
                    UnitPicker("To", to.label, units, search) { toId = it }
                }
            }
            result.fold(
                onSuccess = { number ->
                    AuroraCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp)) {
                            Eyebrow("Converted value")
                            Text(formatConversion(number), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text("${from.symbol}  →  ${to.symbol}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                onFailure = { Text(it.message ?: "Invalid input", color = MaterialTheme.colorScheme.error) }
            )
            Text("Temperature conversions include offsets. Other categories use their defined SI conversion factors.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CategoryPicker(current: UnitConverter.Category, onSelect: (UnitConverter.Category) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        androidx.compose.material3.Button(onClick = { expanded = true }) { Text(current.label) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            UnitConverter.categories().forEach { category ->
                DropdownMenuItem(text = { Text(category.label) }, onClick = { onSelect(category); expanded = false })
            }
        }
    }
}

@Composable
private fun UnitPicker(label: String, selectedLabel: String, units: List<UnitConverter.Unit>, search: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        TextButton(onClick = { expanded = true }) { Text(selectedLabel, fontWeight = FontWeight.SemiBold) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            units.filter { it.label.contains(search, ignoreCase = true) || it.symbol.contains(search, ignoreCase = true) }.forEach { unit ->
                DropdownMenuItem(text = { Text("${unit.label} (${unit.symbol})") }, onClick = { onSelect(unit.id); expanded = false })
            }
        }
    }
}

private fun formatConversion(value: Double): String = if (value == 0.0) "0" else String.format(java.util.Locale.US, "%.10g", value)
