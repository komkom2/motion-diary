package com.kom2.motiondialy.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

private object Keys {
    val BACKGROUND_COLOR = intPreferencesKey("background_color_int")
    val MAIN_COLOR = intPreferencesKey("main_color_int")
}

class SettingsDataStore(private val context: Context) {

    val backgroundColor: Flow<Int?> = context.settingsDataStore.data.map { prefs ->
        prefs[Keys.BACKGROUND_COLOR]
    }

    val mainColor: Flow<Int?> = context.settingsDataStore.data.map { prefs ->
        prefs[Keys.MAIN_COLOR]
    }

    suspend fun setBackgroundColor(value: Int) {
        context.settingsDataStore.edit { it[Keys.BACKGROUND_COLOR] = value }
    }

    suspend fun setMainColor(value: Int) {
        context.settingsDataStore.edit { it[Keys.MAIN_COLOR] = value }
    }
}
