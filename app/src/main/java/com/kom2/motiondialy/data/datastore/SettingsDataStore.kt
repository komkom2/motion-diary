package com.kom2.motiondialy.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

private object Keys {
    /** 0 = light(white), 1 = dark(black) */
    val BACKGROUND_MODE = intPreferencesKey("background_mode")
    val MAIN_COLOR = intPreferencesKey("main_color_int")
    /** "ja" or "en" */
    val LANGUAGE = stringPreferencesKey("language")
    /** Install YearMonth as YYYYMM (e.g. 202602) */
    val INSTALL_YEAR_MONTH = intPreferencesKey("install_year_month")
}

class SettingsDataStore(private val context: Context) {

    val backgroundMode: Flow<Int?> = context.settingsDataStore.data.map { prefs ->
        prefs[Keys.BACKGROUND_MODE]
    }

    val mainColor: Flow<Int?> = context.settingsDataStore.data.map { prefs ->
        prefs[Keys.MAIN_COLOR]
    }

    val language: Flow<String> = context.settingsDataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE] ?: "ja"
    }

    val installYearMonth: Flow<Int?> = context.settingsDataStore.data.map { prefs ->
        prefs[Keys.INSTALL_YEAR_MONTH]
    }

    suspend fun ensureInstallYearMonthInitialized() {
        val current = context.settingsDataStore.data.first()[Keys.INSTALL_YEAR_MONTH]
        if (current != null) return
        val now = YearMonth.now()
        val yyyymm = (now.year * 100) + now.monthValue
        context.settingsDataStore.edit { it[Keys.INSTALL_YEAR_MONTH] = yyyymm }
    }

    suspend fun setBackgroundMode(value: Int) {
        context.settingsDataStore.edit { it[Keys.BACKGROUND_MODE] = value }
    }

    suspend fun setMainColor(value: Int) {
        context.settingsDataStore.edit { it[Keys.MAIN_COLOR] = value }
    }

    suspend fun setLanguage(value: String) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = value }
    }
}
