package com.kom2.motiondialy

import android.app.Application
import androidx.room.Room
import com.kom2.motiondialy.data.local.AppDatabase
import com.kom2.motiondialy.data.datastore.SettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MotionDialyApplication : Application() {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "motion_dialy_db"
        ).fallbackToDestructiveMigration().build()
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(applicationContext)
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            settingsDataStore.ensureInstallYearMonthInitialized()
        }
    }
}
