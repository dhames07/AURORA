package com.aurora.calculator.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.calculator.domain.math.MathEngine
import kotlin.math.abs

@Composable
fun GraphScreen(angleMode: MathEngine.AngleMode, onAngleMode: (MathEngine.AngleMode) -> Unit, onBack: () -> Unit) {
    var expression by remember { mutableStateOf("x^2") }
    var scale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var selectedPoint by remember { mutableStateOf<Offset?>(null) }
    var selectedCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    val functions = remember(expression) {
        expression.split(';', '\n')
            .map { it.substringAfter("=", it).trim() }
            .filter { it.isNotBlank() }
            .take(5)
    }
    LaunchedEffect(expression) {
        selectedPoint = null
        selectedCoords = null
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Graphing workspace", "Plot y = f(x), pinch to zoom and drag to pan", onBack)
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = expression, onValueChange = { expression = it.take(240) },
                modifier = Modifier.fillMaxWidth(), label = { Text("Functions · y = (separate with ;)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row {
                    TextButton(onClick = { onAngleMode(if (angleMode == MathEngine.AngleMode.DEG) MathEngine.AngleMode.RAD else MathEngine.AngleMode.DEG) }) {
                        Text(angleMode.name, color = MaterialTheme.colorScheme.primary)
                    }
                    TextButton(onClick = { scale = (scale / 1.25f).coerceAtLeast(0.25f); selectedPoint = null; selectedCoords = null }) { Text("−") }
                    TextButton(onClick = { scale = (scale * 1.25f).coerceAtMost(12f); selectedPoint = null; selectedCoords = null }) { Text("+") }
                }
                TextButton(onClick = { scale = 1f; panX = 0f; panY = 0f; selectedPoint = null; selectedCoords = null }) { Text("Reset view") }
            }
            val lineColors = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary,
                MaterialTheme.colorScheme.tertiary,
                MaterialTheme.colorScheme.error,
                MaterialTheme.colorScheme.onSurface
            )
            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.27f)
            val axisColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            val markerColor = MaterialTheme.colorScheme.tertiary
            val primaryFunction = functions.firstOrNull().orEmpty()
            Canvas(
                Modifier.fillMaxWidth().weight(1f).padding(bottom = 14.dp)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.25f, 12f)
                            panX += pan.x
                            panY += pan.y
                            selectedPoint = null
                            selectedCoords = null
                        }
                    }
                    .pointerInput(expression, angleMode, scale, panX, panY) {
                        detectTapGestures { point ->
                            selectedPoint = point
                            val unit = 48f * scale
                            val worldX = (point.x - size.width / 2f - panX) / unit
                            val worldY = runCatching { MathEngine.evaluate(primaryFunction, angleMode, mapOf("x" to worldX.toDouble())).value.toDouble() }.getOrNull()
                            selectedCoords = worldY?.takeIf { it.isFinite() }?.let { worldX.toDouble() to it }
                        }
                    }
            ) {
                val centerX = size.width / 2f + panX
                val centerY = size.height / 2f + panY
                val unit = 48f * scale
                val step = (unit).coerceIn(14f, 160f)
                var xGrid = centerX % step
                while (xGrid < size.width) {
                    drawLine(gridColor, Offset(xGrid, 0f), Offset(xGrid, size.height), 1f)
                    xGrid += step
                }
                var yGrid = centerY % step
                while (yGrid < size.height) {
                    drawLine(gridColor, Offset(0f, yGrid), Offset(size.width, yGrid), 1f)
                    yGrid += step
                }
                drawLine(axisColor, Offset(centerX, 0f), Offset(centerX, size.height), 2f)
                drawLine(axisColor, Offset(0f, centerY), Offset(size.width, centerY), 2f)

                val samples = size.width.toInt().coerceAtLeast(100)
                functions.forEachIndexed { functionIndex, function ->
                    val graph = Path()
                    var started = false
                    for (px in 0..samples) {
                        val worldX = (px - centerX) / unit
                        val worldY = runCatching { MathEngine.evaluate(function, angleMode, mapOf("x" to worldX.toDouble())).value.toDouble() }.getOrNull()
                        val py = worldY?.let { centerY - it.toFloat() * unit }
                        if (py != null && py.isFinite() && abs(py) < size.height * 8f) {
                            if (!started) { graph.moveTo(px.toFloat(), py); started = true } else graph.lineTo(px.toFloat(), py)
                        } else started = false
                    }
                    drawPath(graph, lineColors[functionIndex % lineColors.size], style = Stroke(width = 4f, cap = StrokeCap.Round))
                }

                selectedPoint?.let { point ->
                    val worldX = (point.x - centerX) / unit
                    val worldY = runCatching { MathEngine.evaluate(primaryFunction, angleMode, mapOf("x" to worldX.toDouble())).value.toDouble() }.getOrNull()
                    if (worldY != null && worldY.isFinite()) {
                        val plotY = centerY - worldY.toFloat() * unit
                        drawLine(markerColor, Offset(point.x, 0f), Offset(point.x, size.height), 1.5f)
                        drawCircle(markerColor, 6f, Offset(point.x, plotY))
                    }
                }
            }
            if (functions.size > 1) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    functions.forEachIndexed { index, function ->
                        Text("● ${function.take(12)}", color = lineColors[index % lineColors.size], fontSize = 11.sp)
                    }
                }
            }
            selectedCoords?.let { (x, y) ->
                Text("${primaryFunction.take(14)}  ·  x = ${"%.4f".format(x)}    y = ${"%.4f".format(y)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            Text("Separate up to five functions with semicolons. Invalid domains are skipped. Example: sin(x); 2x+5; log(x); x^2", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}
