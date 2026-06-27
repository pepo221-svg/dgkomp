package com.dgkomp.pvbattery.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pv_battery_settings")

class SettingsStore(private val context: Context) {
    val settingsFlow: Flow<AppSettings> =
        context.dataStore.data.map { prefs ->
            AppSettings(
                apiUrl = prefs[KEY_API_URL].orEmpty(),
                apiToken = prefs[KEY_API_TOKEN].orEmpty(),
                lowThreshold = prefs[KEY_LOW_THRESHOLD] ?: 20,
                highThreshold = prefs[KEY_HIGH_THRESHOLD] ?: 90
            )
        }

    suspend fun update(
        apiUrl: String,
        apiToken: String,
        lowThreshold: Int,
        highThreshold: Int
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_API_URL] = apiUrl.trim()
            prefs[KEY_API_TOKEN] = apiToken.trim()
            prefs[KEY_LOW_THRESHOLD] = lowThreshold.coerceIn(0, 100)
            prefs[KEY_HIGH_THRESHOLD] = highThreshold.coerceIn(0, 100)
        }
    }

    companion object {
        private val KEY_API_URL = stringPreferencesKey("api_url")
        private val KEY_API_TOKEN = stringPreferencesKey("api_token")
        private val KEY_LOW_THRESHOLD = intPreferencesKey("low_threshold")
        private val KEY_HIGH_THRESHOLD = intPreferencesKey("high_threshold")
    }
}
