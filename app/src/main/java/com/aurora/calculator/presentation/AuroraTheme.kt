package com.aurora.calculator.presentation

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.isSystemInDarkTheme

private val Midnight = darkColorScheme(
    primary = Color(0xFF7CE0D0), onPrimary = Color(0xFF06211D),
    secondary = Color(0xFF9DBAEF), onSecondary = Color(0xFF0B1C35),
    tertiary = Color(0xFFC4A5F5), background = Color(0xFF090E19),
    surface = Color(0xFF111A2A), surfaceVariant = Color(0xFF1B2639),
    onBackground = Color(0xFFEAF0FA), onSurface = Color(0xFFEAF0FA),
    onSurfaceVariant = Color(0xFFAAB7C9), outline = Color(0xFF34445B)
)
private val Amoled = Midnight.copy(
    background = Color.Black, surface = Color(0xFF050505), surfaceVariant = Color(0xFF111111),
    outline = Color(0xFF303030)
)
private val Pearl = lightColorScheme(
    primary = Color(0xFF087F79), onPrimary = Color.White,
    secondary = Color(0xFF4E6392), onSecondary = Color.White,
    tertiary = Color(0xFF7250A6), background = Color(0xFFF4F6FA),
    surface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFFE8ECF3),
    onBackground = Color(0xFF152033), onSurface = Color(0xFF152033),
    onSurfaceVariant = Color(0xFF56647A), outline = Color(0xFFC5CEDB)
)
private val Aurora = Midnight.copy(
    primary = Color(0xFFB7A2FF), secondary = Color(0xFF71DBD1),
    tertiary = Color(0xFFFFA8C8), surface = Color(0xFF15172D),
    surfaceVariant = Color(0xFF252743)
)

@Composable
fun AuroraTheme(theme: String, accent: String, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val isDark = when (theme) {
        "PEARL" -> false
        "DYNAMIC" -> isSystemInDarkTheme()
        else -> true
    }
    val base = when (theme) {
        "AMOLED" -> Amoled
        "PEARL" -> Pearl
        "AURORA" -> Aurora
        "DYNAMIC" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else Midnight
        else -> Midnight
    }
    val accentColor = when (accent) {
        "BLUE" -> Color(0xFF80A8FF)
        "VIOLET" -> Color(0xFFB7A2FF)
        "PINK" -> Color(0xFFFF9DC8)
        "AMBER" -> Color(0xFFFFC66D)
        else -> Color(0xFF7CE0D0)
    }
    MaterialTheme(colorScheme = base.copy(primary = accentColor), content = content)
}
