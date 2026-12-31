package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ai.SolarAlertSettings
import com.example.ui.theme.SolarThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val THEME_SHARED_PREFS_NAME = "vtsolar_theme_prefs"
private const val KEY_SELECTED_THEME_MODE = "selected_theme_mode"
private const val KEY_SHOW_INFO_HEADER_BAR = "show_info_header_bar"
private const val KEY_AI_LOW_BATTERY_V = "ai_low_battery_threshold_v"
private const val KEY_AI_HIGH_TEMP_C = "ai_high_temp_threshold_c"
private const val KEY_AI_VOICE_ALERTS_ENABLED = "ai_voice_alerts_enabled"

private val Context.solarDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vtsolar_preferences",
)

data class SolarUserPreferences(
    val keepScreenOn: Boolean = false,
    val themeMode: SolarThemeMode = SolarThemeMode.LIGHT_NEUMORPHISM,
    val showInfoHeaderBar: Boolean = true,
    val alertSettings: SolarAlertSettings = SolarAlertSettings(),
    val fabVerticalFraction: Float = 0.04f,
    val fabAnchoredRight: Boolean = true,
)

class SolarPreferencesRepository(
    private val context: Context,
) {
    private val themePrefs = context.applicationContext.getSharedPreferences(
        THEME_SHARED_PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    private object Keys {
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val ORANGE_GRAY_THEME_ENABLED = booleanPreferencesKey("orange_gray_theme_enabled")
        val FAB_VERTICAL_FRACTION = floatPreferencesKey("fab_vertical_fraction")
        val FAB_ANCHORED_RIGHT = booleanPreferencesKey("fab_anchored_right")
    }

    /**
     * Synchronously reads the user's persisted theme mode from SharedPreferences so the
     * Activity status bar, root surface, and WebView initialize without any color flicker.
     * Defaults to [SolarThemeMode.LIGHT_NEUMORPHISM] ("Xám sáng nổi").
     */
    fun getSavedThemeMode(): SolarThemeMode {
        val stored = themePrefs.getString(KEY_SELECTED_THEME_MODE, null)
        return SolarThemeMode.fromStorageKey(stored)
    }

    /**
     * Persists the selected theme mode directly into SharedPreferences.
     */
    fun saveThemeMode(mode: SolarThemeMode) {
        themePrefs.edit()
            .putString(KEY_SELECTED_THEME_MODE, mode.storageKey)
            .apply()
    }

    /**
     * Reads whether the compact Clock / Solar-Lunar Calendar / Weather header bar is shown.
     * Defaults to true (enabled).
     */
    fun getShowInfoHeaderBar(): Boolean {
        return themePrefs.getBoolean(KEY_SHOW_INFO_HEADER_BAR, true)
    }

    /**
     * Persists visibility of the compact Clock / Calendar / Weather header bar into SharedPreferences.
     */
    fun saveShowInfoHeaderBar(enabled: Boolean) {
        themePrefs.edit()
            .putBoolean(KEY_SHOW_INFO_HEADER_BAR, enabled)
            .apply()
    }

    fun getAlertSettings(): SolarAlertSettings {
        return SolarAlertSettings(
            lowBatteryThresholdV = themePrefs.getFloat(KEY_AI_LOW_BATTERY_V, 11.5f),
            highTempThresholdC = themePrefs.getInt(KEY_AI_HIGH_TEMP_C, 55).coerceIn(40, 80),
            voiceAlertsEnabled = themePrefs.getBoolean(KEY_AI_VOICE_ALERTS_ENABLED, true),
        )
    }

    fun saveAlertSettings(settings: SolarAlertSettings) {
        themePrefs.edit()
            .putFloat(KEY_AI_LOW_BATTERY_V, settings.lowBatteryThresholdV)
            .putInt(KEY_AI_HIGH_TEMP_C, settings.highTempThresholdC.coerceIn(40, 80))
            .putBoolean(KEY_AI_VOICE_ALERTS_ENABLED, settings.voiceAlertsEnabled)
            .apply()
    }

    val preferencesFlow: Flow<SolarUserPreferences> = context.solarDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            // Respect SharedPreferences as primary source of truth; default to Xám sáng nổi
            val savedKey = themePrefs.getString(KEY_SELECTED_THEME_MODE, null)
            val resolvedTheme = if (savedKey != null) {
                SolarThemeMode.fromStorageKey(savedKey)
            } else {
                val legacyEnabled = prefs[Keys.ORANGE_GRAY_THEME_ENABLED]
                if (legacyEnabled == false) {
                    SolarThemeMode.ORIGINAL_WEB
                } else {
                    SolarThemeMode.LIGHT_NEUMORPHISM
                }
            }

            SolarUserPreferences(
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
                themeMode = resolvedTheme,
                showInfoHeaderBar = getShowInfoHeaderBar(),
                alertSettings = getAlertSettings(),
                fabVerticalFraction = (prefs[Keys.FAB_VERTICAL_FRACTION] ?: 0.04f)
                    .coerceIn(0.02f, 0.88f),
                fabAnchoredRight = prefs[Keys.FAB_ANCHORED_RIGHT] ?: true,
            )
        }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.solarDataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun saveFabPosition(
        verticalFraction: Float,
        anchoredRight: Boolean,
    ) {
        context.solarDataStore.edit { prefs ->
            prefs[Keys.FAB_VERTICAL_FRACTION] = verticalFraction.coerceIn(0.02f, 0.88f)
            prefs[Keys.FAB_ANCHORED_RIGHT] = anchoredRight
        }
    }
}
