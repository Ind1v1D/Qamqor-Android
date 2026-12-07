package com.example.qamqorapp.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.qamqorapp.domain.model.ThemeMode
import com.example.qamqorapp.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings_prefs",
)

class DataStoreSettingsRepository(
    context: Context,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : SettingsRepository {

    private val dataStore = context.applicationContext.settingsDataStore

    override val themeMode: StateFlow<ThemeMode> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs ->
            when (prefs[KEY_THEME]) {
                "light" -> ThemeMode.LIGHT
                "dark" -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    override val language: StateFlow<String> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs -> prefs[KEY_LANGUAGE] ?: "en" }
        .stateIn(scope, SharingStarted.Eagerly, "en")

    override suspend fun setTheme(mode: ThemeMode) {
        val raw = when (mode) {
            ThemeMode.SYSTEM -> "system"
            ThemeMode.LIGHT -> "light"
            ThemeMode.DARK -> "dark"
        }
        dataStore.edit { prefs -> prefs[KEY_THEME] = raw }
    }

    override suspend fun setLanguage(tag: String) {
        val normalized = if (tag.equals("ru", ignoreCase = true)) "ru" else "en"
        dataStore.edit { prefs -> prefs[KEY_LANGUAGE] = normalized }
    }

    override suspend fun askedCameraBefore(): Boolean =
        dataStore.data.first()[KEY_ASKED_CAMERA] ?: false

    override suspend fun setAskedCameraBefore(value: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_ASKED_CAMERA] = value }
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("theme")
        val KEY_LANGUAGE = stringPreferencesKey("lang")
        val KEY_ASKED_CAMERA = booleanPreferencesKey("asked_camera")
    }
}
