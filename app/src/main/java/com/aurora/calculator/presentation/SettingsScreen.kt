package com.aurora.calculator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.calculator.domain.math.MathEngine
import com.aurora.calculator.preferences.AuroraPreferences
import com.aurora.calculator.preferences.PreferenceRepository
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(preferences: AuroraPreferences, repository: PreferenceRepository, onNavigate: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Preferences", "Make the workspace feel like yours")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            SettingGroup("Appearance") {
                Text("Theme", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("MIDNIGHT" to "Midnight", "AMOLED" to "AMOLED", "PEARL" to "Pearl", "AURORA" to "Aurora", "DYNAMIC" to "Dynamic").forEach { (key, label) ->
                        TextButton(onClick = { scope.launch { repository.setTheme(key) } }) {
                            Text(label, color = if (preferences.theme == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (preferences.theme == key) FontWeight.Bold else FontWeight.Normal, fontSize = 11.sp)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("TEAL", "BLUE", "VIOLET", "PINK", "AMBER").forEach { color ->
                        TextButton(onClick = { scope.launch { repository.setAccent(color) } }) {
                            Text("● $color", color = if (preferences.accent == color) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                    }
                }
            }
            SettingGroup("Default calculator") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Start in", fontWeight = FontWeight.Medium)
                        Text("Choose the calculator shown when AURORA opens", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                    listOf("STANDARD" to "Standard", "SCIENTIFIC" to "Scientific").forEach { (mode, label) ->
                        TextButton(onClick = { scope.launch { repository.setDefaultMode(mode) } }) {
                            Text(
                                label,
                                color = if (preferences.defaultMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (preferences.defaultMode == mode) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
            SettingGroup("Calculator") {
                SettingSwitch("Button vibration", "Soft haptic feedback when tapping keys", preferences.haptics) { scope.launch { repository.setHaptics(it) } }
                SettingSwitch("Button sounds", "Sound feedback is off by default", preferences.sound) { scope.launch { repository.setSound(it) } }
                SettingSwitch("Thousands separators", "Group long values for easier reading", preferences.separators) { scope.launch { repository.setSeparators(it) } }
                Text("Decimal precision · ${preferences.precision} digits", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Slider(value = preferences.precision.toFloat(), onValueChange = { value -> scope.launch { repository.setPrecision(value.toInt()) } }, valueRange = 2f..14f, steps = 11)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("Angle mode", fontWeight = FontWeight.Medium)
                        Text("Used by scientific and graphing tools", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                    TextButton(onClick = { scope.launch { repository.setAngleMode(if (preferences.angleMode == MathEngine.AngleMode.DEG) MathEngine.AngleMode.RAD else MathEngine.AngleMode.DEG) } }) {
                        Text(preferences.angleMode.name, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            SettingGroup("More") {
                TextButton(onClick = { onNavigate(AppRoutes.FAVORITES) }) { Text("Open favorite calculations") }
                TextButton(onClick = { onNavigate(AppRoutes.ABOUT) }) { Text("About AURORA") }
            }
            Text("Your calculation history and preferences stay on this device. No account is required.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SettingGroup(title: String, content: @Composable () -> Unit) {
    AuroraCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Eyebrow(title)
            content()
        }
    }
}

@Composable
private fun SettingSwitch(title: String, detail: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("About AURORA", "Beyond Numbers. Beyond Limits.", onBack)
        Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("AURORA", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
            Text("A thoughtful calculator workspace for everyday arithmetic, scientific exploration, graphing, number systems, conversions and practical finance.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Version 1.0.0 · Local-first · Offline core", fontWeight = FontWeight.SemiBold)
            Text("Currency exchange rates are deliberately not shown until a trusted provider has been configured. No mock quotes or hidden data collection.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}
