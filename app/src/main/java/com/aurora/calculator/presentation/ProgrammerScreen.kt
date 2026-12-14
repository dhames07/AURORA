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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.calculator.domain.programmer.ProgrammerEngine

@Composable
fun ProgrammerScreen(onBack: () -> Unit) {
    var base by remember { mutableStateOf(ProgrammerEngine.Base.DEC) }
    var width by remember { mutableStateOf(ProgrammerEngine.Width.W32) }
    var first by remember { mutableStateOf("255") }
    var second by remember { mutableStateOf("15") }
    var operation by remember { mutableStateOf(ProgrammerEngine.Operation.AND) }
    val calculation = remember(first, second, base, width, operation) {
        runCatching {
            val a = ProgrammerEngine.parse(first, base)
            val b = if (operation == ProgrammerEngine.Operation.NOT) java.math.BigInteger.ZERO else ProgrammerEngine.parse(second, base)
            ProgrammerEngine.display(ProgrammerEngine.operate(a, b, operation, width), width)
        }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Programmer", "Base conversion and fixed-width bitwise operations", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Eyebrow("Number base")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ProgrammerEngine.Base.entries.forEach { item ->
                    TextButton(onClick = { base = item }) {
                        Text(item.label, color = if (base == item) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (base == item) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
            Eyebrow("Integer width")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ProgrammerEngine.Width.entries.forEach { item ->
                    TextButton(onClick = { width = item }) {
                        Text("${item.bits}-bit", color = if (width == item) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            OutlinedTextField(first, { first = it.take(70) }, modifier = Modifier.fillMaxWidth(), label = { Text("Value A (${base.label})") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii))
            if (operation != ProgrammerEngine.Operation.NOT) {
                OutlinedTextField(second, { second = it.take(70) }, modifier = Modifier.fillMaxWidth(), label = { Text("Value B (${base.label})") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii))
            }
            Eyebrow("Operation")
            val ops = ProgrammerEngine.Operation.entries
            ops.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { item ->
                        Button(onClick = { operation = item }, modifier = Modifier.weight(1f)) {
                            Text(if (item == operation) "✓ ${item.name}" else item.name, fontSize = 11.sp)
                        }
                    }
                }
            }
            calculation.fold(
                onSuccess = { result ->
                    AuroraCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Eyebrow("Result · ${width.bits}-bit unsigned")
                            BaseResult("BIN", result.binary)
                            BaseResult("OCT", result.octal)
                            BaseResult("DEC", result.decimal)
                            BaseResult("HEX", result.hex)
                        }
                    }
                },
                onFailure = { Text(it.message ?: "Invalid number", color = MaterialTheme.colorScheme.error) }
            )
            Text("Values are interpreted as unsigned bit patterns and masked to the selected width. Right shift is logical (zero-fill).", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun BaseResult(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.18f))
        Text(value, fontSize = 13.sp, modifier = Modifier.weight(0.82f))
    }
}
