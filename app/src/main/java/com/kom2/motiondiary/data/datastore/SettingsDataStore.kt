package com.kom2.motiondiary.data.datastore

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
/*
 * SettingsDataStore.kt
 *
 * アプリ設定を保存するDataStoreクラス
 *
 * 主な役割
 * ・背景モード保存
 * ・メインカラー保存
 * ・言語設定保存
 * ・アプリインストール年月保存
 *
 * DataStore(Preferences)を使用して永続保存する
 */


/*
 * Context拡張プロパティ
 *
 * アプリ全体で使用するSettings DataStore
 */
private val Context.settingsDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "settings")



/*
 * DataStoreで使用するキー定義
 */
private object Keys {

    /*
     * 背景モード
     *
     * 0 = ライト
     * 1 = ダーク
     */
    val BACKGROUND_MODE =
        intPreferencesKey("background_mode")

    /*
     * メインテーマカラー
     *
     * Color Int形式で保存
     */
    val MAIN_COLOR =
        intPreferencesKey("main_color_int")

    /*
     * 言語設定
     *
     * "ja" = 日本語
     * "en" = 英語
     */
    val LANGUAGE =
        stringPreferencesKey("language")


    /*
     * 人物像設定
     *
     */
    val PERSONA =
        stringPreferencesKey("parsona")

    /*
     * アプリインストール年月
     *
     * YYYYMM形式
     * 例: 202602
     */
    val INSTALL_YEAR_MONTH =
        intPreferencesKey("install_year_month")
}



/*
 * SettingsDataStore
 *
 * DataStoreをラップして
 * 設定の取得・保存を行うクラス
 */
class SettingsDataStore(

    // アプリケーションContext
    private val context: Context

) {

    /*
     * 背景モード取得
     */
    val backgroundMode: Flow<Int?> =
        context.settingsDataStore.data.map { prefs ->
            prefs[Keys.BACKGROUND_MODE]
        }

    /*
     * メインカラー取得
     */
    val mainColor: Flow<Int?> =
        context.settingsDataStore.data.map { prefs ->
            prefs[Keys.MAIN_COLOR]
        }

    /*
     * 言語設定取得
     *
     * 未設定の場合は日本語をデフォルト
     */
    val language: Flow<String> =
        context.settingsDataStore.data.map { prefs ->
            prefs[Keys.LANGUAGE] ?: "ja"
        }

    /*
  * 言語設定取得
  *
  * 未設定の場合はデフォルト設定
  */
    val persona: Flow<String> =
        context.settingsDataStore.data.map { prefs ->
            prefs[Keys.PERSONA] ?: "優しくて落ち着く人"
        }

    /*
     * インストール年月取得
     */
    val installYearMonth: Flow<Int?> =
        context.settingsDataStore.data.map { prefs ->
            prefs[Keys.INSTALL_YEAR_MONTH]
        }

    /*
     * インストール年月初期化
     *
     * 初回起動時のみ現在年月を保存
     */
    suspend fun ensureInstallYearMonthInitialized() {

        // 現在保存されている値
        val current =
            context.settingsDataStore.data.first()[Keys.INSTALL_YEAR_MONTH]

        // 既に保存されていれば何もしない
        if (current != null) return

        // 現在年月取得
        val now = YearMonth.now()

        // YYYYMM形式へ変換
        val yyyymm = (now.year * 100) + now.monthValue

        // DataStoreへ保存
        context.settingsDataStore.edit {
            it[Keys.INSTALL_YEAR_MONTH] = yyyymm
        }
    }

    /*
     * 背景モード保存
     */
    suspend fun setBackgroundMode(value: Int) {
        context.settingsDataStore.edit {
            it[Keys.BACKGROUND_MODE] = value
        }
    }

    /*
     * メインカラー保存
     */
    suspend fun setMainColor(value: Int) {
        context.settingsDataStore.edit {
            it[Keys.MAIN_COLOR] = value
        }
    }

    /*
     * 言語設定保存
     */
    suspend fun setLanguage(value: String) {
        context.settingsDataStore.edit {
            it[Keys.LANGUAGE] = value
        }
    }


    /*
     * 人物像保存
     */
    suspend fun setPersona(value: String) {
        context.settingsDataStore.edit {
            it[Keys.PERSONA] = value
        }
    }
}
