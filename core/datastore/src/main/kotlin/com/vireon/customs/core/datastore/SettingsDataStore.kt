package com.vireon.customs.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode") // "light", "dark", "system"
        val LANGUAGE = stringPreferencesKey("language") // "ru", "uz"
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val BASE_URL = stringPreferencesKey("base_url")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
    }

    val themeMode: Flow<String> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.THEME_MODE] ?: "system" }

    val language: Flow<String> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.LANGUAGE] ?: "ru" }

    val notificationsEnabled: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.NOTIFICATIONS_ENABLED] ?: true }

    val biometricEnabled: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.BIOMETRIC_ENABLED] ?: false }

    val baseUrl: Flow<String> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.BASE_URL] ?: "http://192.168.1.47/api/" }

    val offlineMode: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences -> preferences[Keys.OFFLINE_MODE] ?: false }

    suspend fun setThemeMode(mode: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.THEME_MODE] = mode
        }
    }

    suspend fun setLanguage(language: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.LANGUAGE] = language
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun setBaseUrl(url: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.BASE_URL] = url
        }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[Keys.OFFLINE_MODE] = enabled
        }
    }
}