package com.kom2.motiondiary

import android.app.Application
import androidx.room.Room
import com.kom2.motiondiary.data.local.AppDatabase
import com.kom2.motiondiary.data.datastore.SettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
/**
 * MotionDiaryApplication
 *
 * アプリ全体で共有する初期化処理を行う Application クラス。
 *
 * 主な役割
 * ・Roomデータベースの生成
 * ・SettingsDataStoreの生成
 * ・アプリ初回起動時の設定初期化
 */
class MotionDiaryApplication : Application() {

    /**
     * Roomデータベース
     *
     * lazy を使って、最初にアクセスされたときに初期化する。
     */
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "motion_diary_db" // データベース名
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            // スキーマ変更時に既存DBを削除して作り直す（開発用）
            .fallbackToDestructiveMigration()
            .build()
    }

    /**
     * 設定データを保存する DataStore
     */
    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(applicationContext)
    }

    /**
     * アプリ全体で使用する CoroutineScope
     *
     * IOスレッドでバックグラウンド処理を行う
     */
    private val appScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * アプリ起動時に呼ばれる処理
     */
    override fun onCreate() {
        super.onCreate()

        // アプリ初回起動時にインストール年月を保存
        appScope.launch {
            settingsDataStore.ensureInstallYearMonthInitialized()
        }
    }
}
