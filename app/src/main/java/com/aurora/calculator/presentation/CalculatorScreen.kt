package com.aurora.calculator.presentation

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.calculator.data.CalculationDao
import com.aurora.calculator.data.CalculationEntity
import com.aurora.calculator.domain.math.MathEngine
import com.aurora.calculator.preferences.AuroraPreferences
import com.aurora.calculator.presentation.viewmodel.CalculatorViewModel
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    dao: CalculationDao,
    preferences: AuroraPreferences,
    onNavigate: (String) -> Unit,
    scientific: Boolean,
    onAngleMode: (MathEngine.AngleMode) -> Unit,
    initialExpression: String? = null,
    onInitialExpressionConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val calculatorViewModel: CalculatorViewModel = viewModel()
    val calculatorState by calculatorViewModel.state.collectAsStateWithLifecycle()
    var memory by rememberSaveable { mutableStateOf("0") }
    LaunchedEffect(initialExpression) {
        if (initialExpression != null) {
            calculatorViewModel.setExpression(initialExpression)
            onInitialExpressionConsumed()
        }
    }
    val expression = calculatorState.expression
    val answer = calculatorState.answer
    val lastError = calculatorState.error
    val angleMode = preferences.angleMode
    val preview = remember(expression, angleMode, preferences.precision) {
        if (expression.isBlank()) null else runCatching { MathEngine.evaluate(expression, angleMode, displayPrecision = preferences.precision).display }.getOrNull()
    }
    val visibleResult = preview ?: if (expression.isBlank()) answer else "—"

    fun press(key: String) {
        if (preferences.haptics) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (preferences.sound) view.playSoundEffect(SoundEffectConstants.CLICK)
        if (key == "=") {
            val savedExpression = expression
            val evaluation = calculatorViewModel.press(key, angleMode, preferences.precision)
            if (evaluation != null) scope.launch { dao.insert(CalculationEntity(expression = savedExpression, result = evaluation.display)) }
        } else {
            calculatorViewModel.press(key, angleMode, preferences.precision)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("AURORA", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, letterSpacing = 2.5.sp, fontSize = 19.sp)
                Text("Beyond Numbers. Beyond Limits.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            TextButton(onClick = { onNavigate(if (scientific) AppRoutes.CALCULATOR else AppRoutes.SCIENTIFIC) }) {
                Text(if (scientific) "STANDARD" else "SCIENTIFIC", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                androidx.compose.material3.IconButton(onClick = { onNavigate(AppRoutes.HISTORY) }) {
                    androidx.compose.material3.Icon(Icons.Rounded.History, contentDescription = "Calculation history")
                }
            }
        }

        AuroraCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp), horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("EXPRESSION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    if (scientific) {
                        TextButton(onClick = { onAngleMode(if (angleMode == MathEngine.AngleMode.DEG) MathEngine.AngleMode.RAD else MathEngine.AngleMode.DEG) }) {
                            Text(angleMode.name, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                BasicTextField(
                    value = expression,
                    onValueChange = { calculatorViewModel.setExpression(it) },
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    singleLine = true,
                    textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 22.sp, textAlign = TextAlign.End),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    decorationBox = { inner ->
                        if (expression.isEmpty()) Text("0", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f), fontSize = 22.sp)
                        inner()
                    }
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (lastError != null) {
                        Text(lastError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    } else {
                        Text(if (expression.isBlank()) "RESULT" else "LIVE PREVIEW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    }
                    androidx.compose.material3.IconButton(onClick = {
                        val text = preview ?: if (expression.isBlank()) answer else ""
                        if (text.isNotBlank()) {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText("AURORA result", text))
                        }
                    }, modifier = Modifier.size(34.dp)) {
                        androidx.compose.material3.Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                    androidx.compose.material3.IconButton(onClick = {
                        val result = preview ?: if (expression.isBlank()) answer else "Invalid expression"
                        val share = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "$expression = $result") }
                        context.startActivity(Intent.createChooser(share, "Share calculation"))
                    }, modifier = Modifier.size(34.dp)) {
                        androidx.compose.material3.Icon(Icons.Rounded.Share, contentDescription = "Share calculation", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                    }
                }
                Text(
                    text = displayNumber(visibleResult, preferences.separators, preferences.precision),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = if (visibleResult.length > 16) 32.sp else 40.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1).sp,
                    maxLines = 1
                )
            }
        }

        if (scientific) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf(
                    listOf("sin(", "cos(", "tan(", "asin("),
                    listOf("acos(", "atan(", "sinh(", "cosh("),
                    listOf("tanh(", "log(", "ln(", "exp("),
                    listOf("sqrt(", "cbrt(", "^", "pi")
                ).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { key ->
                            Surface(
                                modifier = Modifier.weight(1f).height(42.dp).clickable { press(key) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                    Text(key.removeSuffix("("), fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("MC", "MR", "M+", "M−").forEach { action ->
                    Surface(
                        modifier = Modifier.weight(1f).height(38.dp).clickable {
                            when (action) {
                                "MC" -> memory = "0"
                                "MR" -> calculatorViewModel.setExpression(memory)
                                "M+" -> {
                                    val current = (preview ?: if (expression.isBlank()) answer else "").toBigDecimalOrNull()
                                    if (current != null) {
                                        val stored = memory.toBigDecimalOrNull() ?: java.math.BigDecimal.ZERO
                                        memory = stored.add(current).stripTrailingZeros().toPlainString()
                                    }
                                }
                                "M−" -> {
                                    val current = (preview ?: if (expression.isBlank()) answer else "").toBigDecimalOrNull()
                                    if (current != null) {
                                        val stored = memory.toBigDecimalOrNull() ?: java.math.BigDecimal.ZERO
                                        memory = stored.subtract(current).stripTrailingZeros().toPlainString()
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Text(if (action == "MR" && memory != "0") "M*" else action, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        val keypad = listOf(
            listOf("AC", "(", ")", "DEL"),
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("±", "0", ".", "+"),
            listOf("%", "!", "^", "=")
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            keypad.forEachIndexed { rowIndex, row ->
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { key ->
                        val isEquals = key == "="
                        val isUtility = key in listOf("AC", "DEL", "%", "!", "^", "(", ")")
                        val display = when (key) { "/" -> "÷"; "*" -> "×"; "-" -> "−"; else -> key }
                        Surface(
                            modifier = Modifier.weight(1f).fillMaxSize().clickable { press(if (key == "DEL") "DEL" else key) },
                            shape = RoundedCornerShape(19.dp),
                            color = when {
                                isEquals -> MaterialTheme.colorScheme.primary
                                isUtility -> MaterialTheme.colorScheme.surfaceVariant
                                key in listOf("+", "-", "*", "/") -> MaterialTheme.colorScheme.surface
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ) {
                            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                                Text(
                                    display,
                                    fontSize = if (key.length > 2) 14.sp else 22.sp,
                                    fontWeight = if (isEquals) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isEquals -> MaterialTheme.colorScheme.onPrimary
                                        isUtility || key in listOf("+", "-", "*", "/") -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun displayNumber(raw: String, grouping: Boolean, precision: Int): String {
    if (!grouping) return raw
    val value = raw.toBigDecimalOrNull() ?: return raw
    val formatter = DecimalFormat("#,##,##,##0.################", DecimalFormatSymbols.getInstance(Locale("en", "IN")))
    formatter.maximumFractionDigits = precision.coerceIn(2, 14)
    formatter.minimumFractionDigits = 0
    return formatter.format(value)
}
