package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.solarDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vtsolar_preferences",
)

data class SolarUserPreferences(
    val keepScreenOn: Boolean = false,
    val orangeGrayThemeEnabled: Boolean = true,
    val fabVerticalFraction: Float = 0.04f,
    val fabAnchoredRight: Boolean = true,
)

class SolarPreferencesRepository(
    private val context: Context,
) {
    private object Keys {
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val ORANGE_GRAY_THEME_ENABLED = booleanPreferencesKey("orange_gray_theme_enabled")
        val FAB_VERTICAL_FRACTION = floatPreferencesKey("fab_vertical_fraction")
        val FAB_ANCHORED_RIGHT = booleanPreferencesKey("fab_anchored_right")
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
            SolarUserPreferences(
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
                orangeGrayThemeEnabled = prefs[Keys.ORANGE_GRAY_THEME_ENABLED] ?: true,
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

    suspend fun setOrangeGrayThemeEnabled(enabled: Boolean) {
        context.solarDataStore.edit { prefs ->
            prefs[Keys.ORANGE_GRAY_THEME_ENABLED] = enabled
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
