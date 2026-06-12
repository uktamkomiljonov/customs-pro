package com.vireon.customs.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

@Singleton
class AuthDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val accessToken: Flow<String?> = context.authDataStore.data
        .map { preferences -> preferences[Keys.ACCESS_TOKEN] }

    val refreshToken: Flow<String?> = context.authDataStore.data
        .map { preferences -> preferences[Keys.REFRESH_TOKEN] }

    val userId: Flow<String?> = context.authDataStore.data
        .map { preferences -> preferences[Keys.USER_ID] }

    val userEmail: Flow<String?> = context.authDataStore.data
        .map { preferences -> preferences[Keys.USER_EMAIL] }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.authDataStore.edit { preferences ->
            preferences[Keys.ACCESS_TOKEN] = accessToken
            preferences[Keys.REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun saveUserInfo(userId: String, email: String) {
        context.authDataStore.edit { preferences ->
            preferences[Keys.USER_ID] = userId
            preferences[Keys.USER_EMAIL] = email
        }
    }

    suspend fun clearAuth() {
        context.authDataStore.edit { preferences ->
            preferences.remove(Keys.ACCESS_TOKEN)
            preferences.remove(Keys.REFRESH_TOKEN)
            preferences.remove(Keys.USER_ID)
            preferences.remove(Keys.USER_EMAIL)
        }
    }
}