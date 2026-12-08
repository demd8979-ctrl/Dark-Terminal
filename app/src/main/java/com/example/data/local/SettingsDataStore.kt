package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dark_terminal_settings")

enum class AppThemeMode(val label: String) {
    DARK_NEON("Dark Terminal (Default)"),
    HIGH_CONTRAST("High-Contrast Neon"),
    LIGHT("Clean Light Mode")
}

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK_NEON,
    val notificationsEnabled: Boolean = false,
    val analyticsEnabled: Boolean = true,
    val ttsSpeechRate: Float = 1.0f,
    val labAuthorizationConfirmed: Boolean = false
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val ANALYTICS_ENABLED = booleanPreferencesKey("analytics_enabled")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
        val LAB_AUTH_CONFIRMED = booleanPreferencesKey("lab_auth_confirmed")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK_NEON.name
        val themeMode = runCatching { AppThemeMode.valueOf(themeStr) }.getOrDefault(AppThemeMode.DARK_NEON)
        AppSettings(
            themeMode = themeMode,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            analyticsEnabled = prefs[Keys.ANALYTICS_ENABLED] ?: true,
            ttsSpeechRate = prefs[Keys.TTS_SPEECH_RATE] ?: 1.0f,
            labAuthorizationConfirmed = prefs[Keys.LAB_AUTH_CONFIRMED] ?: false
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setAnalyticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANALYTICS_ENABLED] = enabled }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEECH_RATE] = rate.coerceIn(0.6f, 1.6f) }
    }

    suspend fun setLabAuthorizationConfirmed(confirmed: Boolean) {
        context.dataStore.edit { it[Keys.LAB_AUTH_CONFIRMED] = confirmed }
    }
}
