package com.cookiesforthought.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Propiedad de extensión top-level (fuera de la clase)
val Context.dataStore by preferencesDataStore(name = "cft_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val SOUND = booleanPreferencesKey("sound_enabled")
        val VIBRATE = booleanPreferencesKey("vibrate_enabled")
    }

    val soundEnabled: Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[Keys.SOUND] ?: true }

    val vibrateEnabled: Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[Keys.VIBRATE] ?: true }

    suspend fun setSound(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setVibrate(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATE] = enabled }
    }
}
