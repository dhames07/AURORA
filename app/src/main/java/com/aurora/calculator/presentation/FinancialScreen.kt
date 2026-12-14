package com.aurora.calculator.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.calculator.domain.finance.FinancialEngine
import java.text.NumberFormat
import java.util.Locale
import java.time.LocalDate

private val moneyFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
private fun money(value: Double): String = if (value.isFinite()) moneyFormat.format(value) else "—"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialScreen(onBack: () -> Unit) {
    val tabs = listOf("GST", "EMI", "Discount", "Tip", "Percent", "Interest", "P/L", "Average", "Ratio", "Age")
    var selected by remember { mutableStateOf(0) }
    var amount by remember { mutableStateOf("10000") }
    var rate by remember { mutableStateOf("18") }
    var duration by remember { mutableStateOf("60") }
    var second by remember { mutableStateOf("10") }
    var people by remember { mutableStateOf("2") }
    var inclusive by remember { mutableStateOf(false) }
    var interstate by remember { mutableStateOf(false) }
    var compounds by remember { mutableStateOf("12") }
    var averageValues by remember { mutableStateOf("10, 20, 30") }
    var birthDate by remember { mutableStateOf("2000-01-01") }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader("Financial toolkit", "Practical calculators with transparent formulas", onBack)
        ScrollableTabRow(selectedTabIndex = selected, edgePadding = 16.dp) {
            tabs.forEachIndexed { index, tab -> Tab(selected = selected == index, onClick = { selected = index }, text = { Text(tab) }) }
        }
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selected) {
                0 -> {
                    Eyebrow("Indian GST")
                    NumberField("Amount (₹)", amount) { amount = it }
                    NumberField("GST rate (%)", rate) { rate = it }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Amount already includes GST")
                        Switch(inclusive, { inclusive = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Inter-state supply (IGST)")
                        Switch(interstate, { interstate = it })
                    }
                    val result = remember(amount, rate, inclusive, interstate) { runCatching { FinancialEngine.gst(amount.toDouble(), rate.toDouble(), inclusive, interstate) } }
                    result.fold(
                        onSuccess = { r -> ResultPanel("GST amount", money(r.tax), listOf("Taxable amount" to money(r.baseAmount), "Total amount" to money(r.total), "CGST" to money(r.cgst), "SGST" to money(r.sgst), "IGST" to money(r.igst))) },
                        onFailure = { ErrorPanel(it.message ?: "Check the entered values") }
                    )
                }
                1 -> {
                    Eyebrow("Loan repayment")
                    NumberField("Principal amount (₹)", amount) { amount = it }
                    NumberField("Annual interest rate (%)", rate) { rate = it }
                    NumberField("Duration (months)", duration) { duration = it }
                    val result = remember(amount, rate, duration) { runCatching { FinancialEngine.emi(amount.toDouble(), rate.toDouble(), duration.toInt()) } }
                    result.fold(
                        onSuccess = { r ->
                            ResultPanel("Monthly EMI", money(r.monthlyEmi), listOf("Principal" to money(r.principal), "Total interest" to money(r.totalInterest), "Total payment" to money(r.totalPayment)))
                            val ratio = (r.principal / r.totalPayment).toFloat().coerceIn(0f, 1f)
                            val principalColor = MaterialTheme.colorScheme.primary
                            val interestColor = MaterialTheme.colorScheme.tertiary
                            Canvas(Modifier.fillMaxWidth().height(14.dp)) {
                                drawRoundRect(interestColor, size = size)
                                drawRoundRect(principalColor, size = size.copy(width = size.width * ratio))
                            }
                            Text("Principal ${(ratio * 100).toInt()}%  ·  Interest ${((1 - ratio) * 100).toInt()}%", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        onFailure = { ErrorPanel(it.message ?: "Check the entered values") }
                    )
                }
                2 -> {
                    Eyebrow("Price reduction")
                    NumberField("Original price (₹)", amount) { amount = it }
                    NumberField("Discount (%)", rate) { rate = it }
                    val result = remember(amount, rate) { runCatching { FinancialEngine.discount(amount.toDouble(), rate.toDouble()) } }
                    result.fold(
                        onSuccess = { r -> ResultPanel("Final price", money(r.finalPrice), listOf("You save" to money(r.discountAmount), "Original price" to money(amount.toDouble()))) },
                        onFailure = { ErrorPanel(it.message ?: "Check the entered values") }
                    )
                }
                3 -> {
                    Eyebrow("Split the bill")
                    NumberField("Bill amount (₹)", amount) { amount = it }
                    NumberField("Tip (%)", rate) { rate = it }
                    NumberField("Number of people", people) { people = it }
                    val result = remember(amount, rate, people) { runCatching { FinancialEngine.tip(amount.toDouble(), rate.toDouble(), people.toInt()) } }
                    result.fold(
                        onSuccess = { (tip, perPerson) -> ResultPanel("Per-person total", money(perPerson), listOf("Tip amount" to money(tip), "Bill + tip" to money(amount.toDouble() + tip))) },
                        onFailure = { ErrorPanel(it.message ?: "Check the entered values") }
                    )
                }
                4 -> {
                    Eyebrow("Percentage")
                    NumberField("Value", amount) { amount = it }
                    NumberField("Percentage (%)", rate) { rate = it }
                    val result = remember(amount, rate) { runCatching { FinancialEngine.percentageOf(amount.toDouble(), rate.toDouble()) } }
                    result.fold(
                        onSuccess = { ResultPanel("Percentage value", money(it), listOf("Base value" to amount, "Rate" to "$rate%")) },
                        onFailure = { ErrorPanel(it.message ?: "Check the entered values") }
                    )
                    NumberField("Compare with another value", second) { second = it }
                    val change = remember(amount, second) { runCatching { FinancialEngine.percentageChange(amount.toDouble(), second.toDouble()) } }
                    change.fold(onSuccess = { Text("Change: ${"%.2f".format(it)}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) }, onFailure = {})
                    val difference = remember(amount, second) { runCatching { FinancialEngine.percentageDifference(amount.toDouble(), second.toDouble()) } }
                    difference.fold(
                        onSuccess = { Text("Percentage difference: ${"%.2f".format(it)}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) },
                        onFailure = { Text(it.message ?: "Percentage difference unavailable", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp) }
                    )
                }
                5 -> {
                    Eyebrow("Interest growth")
                    NumberField("Principal amount (₹)", amount) { amount = it }
                    NumberField("Annual interest rate (%)", rate) { rate = it }
                    NumberField("Time (years)", duration) { duration = it }
                    NumberField("Compounds per year", compounds) { compounds = it }
                    val simple = remember(amount, rate, duration) { runCatching { FinancialEngine.simpleInterest(amount.toDouble(), rate.toDouble(), duration.toDouble()) } }
                    val compound = remember(amount, rate, duration, compounds) { runCatching { FinancialEngine.compoundAmount(amount.toDouble(), rate.toDouble(), duration.toDouble(), compounds.toInt()) } }
                    simple.fold(onSuccess = { Text("Simple interest: ${money(it)}") }, onFailure = { ErrorPanel(it.message ?: "Invalid input") })
                    compound.fold(onSuccess = { ResultPanel("Compound amount", money(it), listOf("Compound interest" to money(it - amount.toDouble()))) }, onFailure = { ErrorPanel(it.message ?: "Invalid input") })
                }
                6 -> {
                    Eyebrow("Profit and loss")
                    NumberField("Cost price (₹)", amount) { amount = it }
                    NumberField("Selling price (₹)", second) { second = it }
                    val result = remember(amount, second) { runCatching { FinancialEngine.profitLoss(amount.toDouble(), second.toDouble()) } }
                    result.fold(onSuccess = { (difference, percent) -> ResultPanel(if (difference >= 0) "Profit" else "Loss", money(kotlin.math.abs(difference)), listOf("Change" to "${"%.2f".format(percent)}%")) }, onFailure = { ErrorPanel(it.message ?: "Invalid input") })
                }
                7 -> {
                    Eyebrow("Average")
                    androidx.compose.material3.OutlinedTextField(averageValues, { averageValues = it.take(200) }, label = { Text("Values separated by commas") }, modifier = Modifier.fillMaxWidth())
                    val result = remember(averageValues) { runCatching { FinancialEngine.average(averageValues.split(',').map { it.trim().toDouble() }) } }
                    result.fold(onSuccess = { ResultPanel("Arithmetic mean", "%.6g".format(it), listOf("Values" to averageValues)) }, onFailure = { ErrorPanel(it.message ?: "Enter valid values") })
                }
                8 -> {
                    Eyebrow("Simplify a ratio")
                    NumberField("First value", amount) { amount = it }
                    NumberField("Second value", second) { second = it }
                    val result = remember(amount, second) { runCatching { FinancialEngine.ratio(amount.toDouble(), second.toDouble()) } }
                    result.fold(onSuccess = { (a, b) -> ResultPanel("Simplified ratio", "$a : $b", listOf("Original" to "$amount : $second")) }, onFailure = { ErrorPanel(it.message ?: "Invalid input") })
                }
                else -> {
                    Eyebrow("Age calculator")
                    androidx.compose.material3.OutlinedTextField(birthDate, { birthDate = it.take(10) }, label = { Text("Birth date · YYYY-MM-DD") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    val result = remember(birthDate) { runCatching { FinancialEngine.age(LocalDate.parse(birthDate)) } }
                    result.fold(onSuccess = { ResultPanel("Your age", "${it.years} years", listOf("Additional months" to "${it.months}", "Additional days" to "${it.days}")) }, onFailure = { ErrorPanel("Enter a valid date in YYYY-MM-DD format") })
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = { onValue(it.filter { c -> c.isDigit() || c == '.' || c == '-' }.take(18)) },
        label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun ResultPanel(title: String, value: String, rows: List<Pair<String, String>>) {
    AuroraCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Eyebrow(title)
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            rows.forEach { (label, amount) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    Text(amount, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ErrorPanel(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
}
