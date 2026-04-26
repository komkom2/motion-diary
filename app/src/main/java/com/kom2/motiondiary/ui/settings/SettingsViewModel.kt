package com.kom2.motiondiary.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
/*
 * SettingsViewModel.kt
 *
 * アプリ設定画面で使用するViewModel
 *
 * 主な役割
 * ・背景モード設定
 * ・メインカラー設定
 * ・言語設定
 *
 * DataStoreを通して設定値を保存・取得する
 */

class SettingsViewModel(

    // 設定データを扱うRepository
    private val settingsRepository: SettingsRepository

) : ViewModel() {

    /*
     * 背景モード設定
     *
     * 例:
     * 0 = システム
     * 1 = ライト
     * 2 = ダーク
     */
    val backgroundMode: StateFlow<Int?> =
        settingsRepository.backgroundMode.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    /*
     * メインカラー設定
     * テーマカラーとして使用
     */
    val mainColor: StateFlow<Int?> =
        settingsRepository.mainColor.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    /*
     * 言語設定
     *
     * "ja" = 日本語
     * "en" = 英語
     */
    val language: StateFlow<String?> =
        settingsRepository.language.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    /*
     * 人物像設定
     *
     */
    val persona: StateFlow<String?> =
        settingsRepository.persona.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    /*
     * 背景モード変更
     */
    fun setBackgroundMode(value: Int) {
        viewModelScope.launch {

            // DataStoreへ保存
            settingsRepository.setBackgroundMode(value)
        }
    }

    /*
     * メインカラー変更
     */
    fun setMainColor(value: Int) {
        viewModelScope.launch {

            // DataStoreへ保存
            settingsRepository.setMainColor(value)
        }
    }

    /*
     * 言語変更
     */
    fun setLanguage(value: String) {
        viewModelScope.launch {

            // DataStoreへ保存
            settingsRepository.setLanguage(value)
        }
    }

//    private val _persona = MutableStateFlow("")
//    val persona: StateFlow<String> = _persona

    fun setPersona(value: String) {
        viewModelScope.launch {
//        _persona.value = value

        // DataStoreへ保存
        settingsRepository.setPersona(value)
        }
    }
}


/*
 * SettingsViewModelFactory
 *
 * SettingsViewModel生成用Factory
 * SettingsRepositoryをViewModelへ注入する
 */
class SettingsViewModelFactory(

    // Applicationクラス
    private val app: MotionDiaryApplication

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // SettingsRepository生成
        val repo = SettingsRepository(app.settingsDataStore)

        // ViewModel生成
        return SettingsViewModel(repo) as T
    }
}
