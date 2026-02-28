package com.kom2.motiondialy.data.repository

import com.kom2.motiondialy.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val dataStore: SettingsDataStore) {

    val backgroundColor: Flow<Int?> = dataStore.backgroundColor
    val mainColor: Flow<Int?> = dataStore.mainColor

    suspend fun setBackgroundColor(value: Int) {
        dataStore.setBackgroundColor(value)
    }

    suspend fun setMainColor(value: Int) {
        dataStore.setMainColor(value)
    }
}
