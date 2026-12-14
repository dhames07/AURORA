package com.aurora.calculator.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aurora.calculator.domain.math.MathEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.auroraDataStore by preferencesDataStore(name = "aurora_preferences")

data class AuroraPreferences(
    val theme: String = "MIDNIGHT",
    val accent: String = "TEAL",
    val haptics: Boolean = true,
    val sound: Boolean = false,
    val precision: Int = 8,
    val separators: Boolean = true,
    val angleMode: MathEngine.AngleMode = MathEngine.AngleMode.DEG,
    val defaultMode: String = "STANDARD"
)

class PreferenceRepository(private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val accent = stringPreferencesKey("accent")
        val haptics = booleanPreferencesKey("haptics")
        val sound = booleanPreferencesKey("sound")
        val precision = intPreferencesKey("precision")
        val separators = booleanPreferencesKey("separators")
        val angle = stringPreferencesKey("angle")
        val defaultMode = stringPreferencesKey("default_mode")
    }

    val preferences: Flow<AuroraPreferences> = context.auroraDataStore.data.map { p ->
        AuroraPreferences(
            theme = p[Keys.theme] ?: "MIDNIGHT",
            accent = p[Keys.accent] ?: "TEAL",
            haptics = p[Keys.haptics] ?: true,
            sound = p[Keys.sound] ?: false,
            precision = (p[Keys.precision] ?: 8).coerceIn(2, 14),
            separators = p[Keys.separators] ?: true,
            angleMode = runCatching { MathEngine.AngleMode.valueOf(p[Keys.angle] ?: "DEG") }.getOrDefault(MathEngine.AngleMode.DEG),
            defaultMode = p[Keys.defaultMode] ?: "STANDARD"
        )
    }

    suspend fun setTheme(value: String) { context.auroraDataStore.edit { it[Keys.theme] = value } }
    suspend fun setAccent(value: String) { context.auroraDataStore.edit { it[Keys.accent] = value } }
    suspend fun setHaptics(value: Boolean) { context.auroraDataStore.edit { it[Keys.haptics] = value } }
    suspend fun setSound(value: Boolean) { context.auroraDataStore.edit { it[Keys.sound] = value } }
    suspend fun setPrecision(value: Int) { context.auroraDataStore.edit { it[Keys.precision] = value.coerceIn(2, 14) } }
    suspend fun setSeparators(value: Boolean) { context.auroraDataStore.edit { it[Keys.separators] = value } }
    suspend fun setAngleMode(value: MathEngine.AngleMode) { context.auroraDataStore.edit { it[Keys.angle] = value.name } }
    suspend fun setDefaultMode(value: String) { context.auroraDataStore.edit { it[Keys.defaultMode] = value } }
}
