package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ai.DEFAULT_SOLAR_SYSTEM_PROFILE
import com.example.ai.SolarAiVoiceGender
import com.example.ai.SolarAlertSettings
import com.example.ui.theme.SolarThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import kotlin.math.roundToInt

private const val THEME_SHARED_PREFS_NAME = "vtsolar_theme_prefs"
private const val KEY_SELECTED_THEME_MODE = "selected_theme_mode"
private const val KEY_AUTO_DAY_NIGHT_THEME = "auto_day_night_theme_enabled"
private const val KEY_SHOW_INFO_HEADER_BAR = "show_info_header_bar"
private const val KEY_AI_LOW_BATTERY_12V = "ai_low_battery_12v_threshold_v"
private const val KEY_AI_LOW_BATTERY_24V = "ai_low_battery_24v_threshold_v"
private const val KEY_AI_HIGH_TEMP_C = "ai_high_temp_threshold_c"
private const val KEY_AI_VOICE_ALERTS_ENABLED = "ai_voice_alerts_enabled"
private const val KEY_AI_VOICE_GENDER = "ai_voice_gender"
private const val KEY_AI_SYSTEM_PROFILE = "ai_system_profile"
private const val KEY_GEMINI_API_KEY = "gemini_api_key"
private const val KEY_SOLAR_IOT_URL = "solar_iot_url"

const val DEFAULT_SOLAR_IOT_URL = "https://solariot.net/app"

private val Context.solarDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vtsolar_preferences",
)

data class SolarUserPreferences(
    val keepScreenOn: Boolean = false,
    val themeMode: SolarThemeMode = SolarThemeMode.ICE_SKY_BLUE_3D,
    val autoDayNightTheme: Boolean = true,
    val showInfoHeaderBar: Boolean = true,
    val alertSettings: SolarAlertSettings = SolarAlertSettings(),
    val aiVoiceGender: SolarAiVoiceGender = SolarAiVoiceGender.FEMALE,
    val systemProfile: String = DEFAULT_SOLAR_SYSTEM_PROFILE,
    val geminiApiKey: String = "",
    val solarIotUrl: String = DEFAULT_SOLAR_IOT_URL,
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

    fun getSavedThemeMode(): SolarThemeMode {
        val stored = themePrefs.getString(KEY_SELECTED_THEME_MODE, null)
        return SolarThemeMode.fromStorageKey(stored)
    }

    fun saveThemeMode(mode: SolarThemeMode) {
        themePrefs.edit()
            .putString(KEY_SELECTED_THEME_MODE, mode.storageKey)
            .apply()
    }

    fun getAutoDayNightTheme(): Boolean {
        return themePrefs.getBoolean(KEY_AUTO_DAY_NIGHT_THEME, true)
    }

    fun saveAutoDayNightTheme(enabled: Boolean) {
        themePrefs.edit()
            .putBoolean(KEY_AUTO_DAY_NIGHT_THEME, enabled)
            .apply()
    }

    fun resolveEffectiveThemeMode(): SolarThemeMode {
        return if (getAutoDayNightTheme()) {
            resolveAutoDayNightThemeMode()
        } else {
            getSavedThemeMode()
        }
    }

    fun getShowInfoHeaderBar(): Boolean {
        return themePrefs.getBoolean(KEY_SHOW_INFO_HEADER_BAR, true)
    }

    fun saveShowInfoHeaderBar(enabled: Boolean) {
        themePrefs.edit()
            .putBoolean(KEY_SHOW_INFO_HEADER_BAR, enabled)
            .apply()
    }

    fun getAlertSettings(): SolarAlertSettings {
        val v12 = roundOneDecimal(themePrefs.getFloat(KEY_AI_LOW_BATTERY_12V, 11.7f).coerceIn(9.5f, 14.5f))
        val v24 = roundOneDecimal(themePrefs.getFloat(KEY_AI_LOW_BATTERY_24V, 24.0f).coerceIn(19.0f, 29.0f))
        return SolarAlertSettings(
            lowBattery12vThresholdV = v12,
            lowBattery24vThresholdV = v24,
            highTempThresholdC = themePrefs.getInt(KEY_AI_HIGH_TEMP_C, 55).coerceIn(40, 80),
            voiceAlertsEnabled = themePrefs.getBoolean(KEY_AI_VOICE_ALERTS_ENABLED, true),
        )
    }

    fun saveAlertSettings(settings: SolarAlertSettings) {
        val v12 = roundOneDecimal(settings.lowBattery12vThresholdV.coerceIn(9.5f, 14.5f))
        val v24 = roundOneDecimal(settings.lowBattery24vThresholdV.coerceIn(19.0f, 29.0f))
        themePrefs.edit()
            .putFloat(KEY_AI_LOW_BATTERY_12V, v12)
            .putFloat(KEY_AI_LOW_BATTERY_24V, v24)
            .putInt(KEY_AI_HIGH_TEMP_C, settings.highTempThresholdC.coerceIn(40, 80))
            .putBoolean(KEY_AI_VOICE_ALERTS_ENABLED, settings.voiceAlertsEnabled)
            .apply()
    }

    fun getSystemProfile(): String {
        return themePrefs.getString(KEY_AI_SYSTEM_PROFILE, null)
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT_SOLAR_SYSTEM_PROFILE
    }

    fun saveSystemProfile(profile: String): String {
        val resolved = profile.trim().ifBlank { DEFAULT_SOLAR_SYSTEM_PROFILE }
        themePrefs.edit()
            .putString(KEY_AI_SYSTEM_PROFILE, resolved)
            .apply()
        return resolved
    }

    fun getAiVoiceGender(): SolarAiVoiceGender {
        val stored = themePrefs.getString(KEY_AI_VOICE_GENDER, null)
        return SolarAiVoiceGender.fromStorageKey(stored)
    }

    fun saveAiVoiceGender(gender: SolarAiVoiceGender) {
        themePrefs.edit()
            .putString(KEY_AI_VOICE_GENDER, gender.storageKey)
            .apply()
    }

    fun getGeminiApiKey(): String {
        return themePrefs.getString(KEY_GEMINI_API_KEY, "")?.trim().orEmpty()
    }

    fun saveGeminiApiKey(apiKey: String): String {
        val cleaned = apiKey.trim()
        themePrefs.edit()
            .putString(KEY_GEMINI_API_KEY, cleaned)
            .apply()
        return cleaned
    }

    fun getSolarIotUrl(): String {
        val saved = themePrefs.getString(KEY_SOLAR_IOT_URL, null)?.trim().orEmpty()
        return saved.ifBlank { DEFAULT_SOLAR_IOT_URL }
    }

    fun saveSolarIotUrl(rawUrl: String): String {
        val cleaned = rawUrl.trim().ifBlank { DEFAULT_SOLAR_IOT_URL }
        themePrefs.edit()
            .putString(KEY_SOLAR_IOT_URL, cleaned)
            .apply()
        return cleaned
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
            val autoDayNight = getAutoDayNightTheme()
            val savedKey = themePrefs.getString(KEY_SELECTED_THEME_MODE, null)
            val resolvedTheme = if (autoDayNight) {
                resolveAutoDayNightThemeMode()
            } else if (savedKey != null) {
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
                autoDayNightTheme = autoDayNight,
                showInfoHeaderBar = getShowInfoHeaderBar(),
                alertSettings = getAlertSettings(),
                aiVoiceGender = getAiVoiceGender(),
                systemProfile = getSystemProfile(),
                geminiApiKey = getGeminiApiKey(),
                solarIotUrl = getSolarIotUrl(),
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

    private fun roundOneDecimal(value: Float): Float = (value * 10f).roundToInt() / 10f

    companion object {
        /**
         * Auto Day/Night schedule:
         * - 06:00 .. 17:59 (Daytime) -> Ice Sky Blue 3D ("Xanh băng")
         * - 18:00 .. 05:59 (Nighttime) -> Ash Gray 3D ("Xám tro 3D")
         */
        fun resolveAutoDayNightThemeMode(hourOfDay: Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)): SolarThemeMode {
            return if (hourOfDay in 6..17) {
                SolarThemeMode.ICE_SKY_BLUE_3D
            } else {
                SolarThemeMode.ASH_GRAY_3D
            }
        }

        /**
         * Normalizes and strictly validates a user-provided Solar IOT URL.
         * Allows only `http://` and `https://` schemes with a valid non-empty host
         * (rejecting dangerous schemes such as `javascript:`, `file:`, `data:`, `content:`).
         */
        fun normalizeAndValidateSolarIotUrl(rawInput: String): String? {
            val cleaned = rawInput
                .trim()
                .removeSurrounding("\"")
                .removeSurrounding("'")
                .replace("\n", "")
                .replace("\r", "")
                .trim()
            if (cleaned.isEmpty() || cleaned.any { it.isWhitespace() }) return null

            val lower = cleaned.lowercase()
            val candidate = when {
                lower.startsWith("https://") || lower.startsWith("http://") -> cleaned
                cleaned.contains("://") -> return null
                Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(cleaned) &&
                    !Regex("^(\\d{1,3}\\.){3}\\d{1,3}:\\d+").containsMatchIn(cleaned) &&
                    !lower.startsWith("localhost:") -> return null
                else -> {
                    val isLocal = lower.startsWith("localhost") ||
                        lower.startsWith("127.") ||
                        lower.startsWith("192.168.") ||
                        lower.startsWith("10.") ||
                        Regex("^172\\.(1[6-9]|2\\d|3[0-1])\\.").containsMatchIn(lower)
                    if (isLocal) "http://$cleaned" else "https://$cleaned"
                }
            }

            val parsed = runCatching { android.net.Uri.parse(candidate) }.getOrNull() ?: return null
            val scheme = parsed.scheme?.lowercase().orEmpty()
            val host = parsed.host?.trim().orEmpty()
            if (scheme != "http" && scheme != "https") return null
            if (host.isEmpty()) return null
            val isValidHost = host.equals("localhost", ignoreCase = true) ||
                host.contains(".")
            if (!isValidHost) return null
            return candidate
        }

        fun extractDisplayHost(url: String): String {
            if (url.isBlank()) return ""
            return runCatching {
                android.net.Uri.parse(url).host?.removePrefix("www.")?.takeIf { it.isNotBlank() }
            }.getOrNull() ?: url.removePrefix("https://").removePrefix("http://").substringBefore("/")
        }
    }
}
