package com.kom2.motiondiary.data.repository

import com.kom2.motiondiary.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow
/**
 * アプリの設定データを管理する Repository クラス
 *
 * ViewModel と DataStore の間に入り、
 * 設定データの取得や保存を行う役割を持つ。
 */
class SettingsRepository(private val dataStore: SettingsDataStore) {

    /**
     * 背景モードの設定を取得する Flow
     * （例：ライトモード / ダークモード）
     */
    val backgroundMode: Flow<Int?> = dataStore.backgroundMode

    /**
     * メインカラー設定を取得する Flow
     * アプリのテーマカラーとして使用される
     */
    val mainColor: Flow<Int?> = dataStore.mainColor

    /**
     * 言語設定を取得する Flow
     * （例："ja", "en" など）
     */
    val language: Flow<String> = dataStore.language

    /**
     * 人物像設定を取得する Flow
     *
     */
    val persona: Flow<String> = dataStore.persona

    /**
     * アプリをインストールした年月を取得する Flow
     * 例：202403 のような形式
     */
    val installYearMonth: Flow<Int?> = dataStore.installYearMonth


    /**
     * インストール年月が未設定の場合のみ初期化する
     * アプリ初回起動時などに使用される
     */
    suspend fun ensureInstallYearMonthInitialized() {
        dataStore.ensureInstallYearMonthInitialized()
    }

    /**
     * 背景モードを保存する
     *
     * @param value 背景モードの値
     */
    suspend fun setBackgroundMode(value: Int) {
        dataStore.setBackgroundMode(value)
    }

    /**
     * メインカラーを保存する
     *
     * @param value カラーテーマの値
     */
    suspend fun setMainColor(value: Int) {
        dataStore.setMainColor(value)
    }

    /**
     * アプリの言語設定を保存する
     *
     * @param value 言語コード（例："ja", "en"）
     */
    suspend fun setLanguage(value: String) {
        dataStore.setLanguage(value)
    }

    /**
     * 振り返りコメントの人物像を保存する
     *
     * @param value ユーザが設定した人物像
     */
    suspend fun setPersona(value: String) {
        dataStore.setPersona(value)
    }
}