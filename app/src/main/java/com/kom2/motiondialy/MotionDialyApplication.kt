package com.kom2.motiondialy

import android.app.Application
import androidx.room.Room
import com.kom2.motiondialy.data.local.AppDatabase

class MotionDialyApplication : Application() {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "motion_dialy_db"
        ).fallbackToDestructiveMigration().build()
    }
}
