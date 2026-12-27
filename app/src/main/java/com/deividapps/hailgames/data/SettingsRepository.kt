package com.deividapps.hailgames.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Preferencias do usuario (hoje: tema). DataStore, escrita fora da main. */
class SettingsRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[themeKey]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }

    private val seasonKey = stringPreferencesKey("season_preference")

    val seasonPreference: Flow<SeasonPreference> = context.dataStore.data.map { prefs ->
        SeasonPreference.entries.firstOrNull { it.name == prefs[seasonKey] }
            ?: SeasonPreference.AUTO
    }

    suspend fun setSeasonPreference(preference: SeasonPreference) {
        context.dataStore.edit { it[seasonKey] = preference.name }
    }
}
