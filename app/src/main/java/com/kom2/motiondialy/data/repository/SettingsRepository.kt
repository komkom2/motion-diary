package com.kom2.motiondialy.data.repository

import com.kom2.motiondialy.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val dataStore: SettingsDataStore) {

    val backgroundMode: Flow<Int?> = dataStore.backgroundMode
    val mainColor: Flow<Int?> = dataStore.mainColor
    val language: Flow<String?> = dataStore.language
    val installYearMonth: Flow<Int?> = dataStore.installYearMonth

    suspend fun ensureInstallYearMonthInitialized() {
        dataStore.ensureInstallYearMonthInitialized()
    }

    suspend fun setBackgroundMode(value: Int) {
        dataStore.setBackgroundMode(value)
    }

    suspend fun setMainColor(value: Int) {
        dataStore.setMainColor(value)
    }

    suspend fun setLanguage(value: String) {
        dataStore.setLanguage(value)
    }
}
