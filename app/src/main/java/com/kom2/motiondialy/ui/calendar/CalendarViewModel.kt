package com.kom2.motiondialy.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.data.local.entity.DayEmotion
import com.kom2.motiondialy.data.local.entity.DiaryMessage
import com.kom2.motiondialy.data.repository.DiaryRepository
import com.kom2.motiondialy.data.repository.SettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
/*
 * CalendarViewModel.kt
 *
 * カレンダー画面で使用するViewModel
 *
 * 主な役割
 * ・日付ごとの感情カラー管理
 * ・選択された日付のメッセージ取得
 * ・設定データ（メインカラー / 言語 / インストール月）の取得
 */

class CalendarViewModel(

    // 日記データを扱うRepository（メッセージ・感情カラー）
    private val diaryRepository: DiaryRepository,

    // 設定データを扱うRepository（テーマカラー / 言語 / インストール日）
    private val settingsRepository: SettingsRepository

) : ViewModel() {

    /*
     * 日付ごとの感情カラーを保持するMap
     * key   : 日付 (Int)
     * value : カラー (Int)
     */
    private val emotionsMap = MutableStateFlow<Map<Int, Int>>(emptyMap())

    // カレンダーで選択された日付
    private val selectedDate = MutableStateFlow<Int?>(null)

    // UIから参照する感情カラーマップ
    val emotions: StateFlow<Map<Int, Int>> = emotionsMap.asStateFlow()

    /*
     * メッセージ履歴がある日付セット
     */
    val datesWithMessages: StateFlow<Set<Int>> =
        diaryRepository.getDatesWithMessages()
            .map { it.toSet() }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptySet()
            )

    /*
     * アプリのメインカラー
     * DataStoreから取得
     */
    val mainColor: StateFlow<Int?> = settingsRepository.mainColor.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    /*
     * アプリのインストール年月
     * カレンダー表示開始月に使用
     */
    val installYearMonth: StateFlow<Int?> = settingsRepository.installYearMonth.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    /*
     * 現在の言語設定
     */
    val language: StateFlow<String?> = settingsRepository.language.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    /*
     * 初期化処理
     * DBからすべての感情カラーを取得してMapへ変換
     */
    init {
        viewModelScope.launch {

            // DBのDayEmotion一覧を監視
            diaryRepository.getAllEmotions().collect { list ->

                // List → Map(日付 → カラー)へ変換
                emotionsMap.value = list.associate { it.date to it.colorInt }
            }
        }
    }

    /*
     * 日付の感情カラー保存
     */
    fun saveEmotion(date: Int, colorInt: Int) {
        viewModelScope.launch {

            diaryRepository.saveEmotion(
                DayEmotion(
                    date = date,
                    colorInt = colorInt
                )
            )
        }
    }

    /*
     * 日付の感情カラー削除
     */
    fun clearEmotion(date: Int) {
        viewModelScope.launch {

            diaryRepository.deleteEmotion(date)
        }
    }

    /*
     * カレンダーで日付を選択
     */
    fun selectDate(date: Int) {
        selectedDate.value = date
    }

    /*
     * 選択された日付のメッセージ一覧
     *
     * selectedDate が変わると
     * DBからその日のメッセージを取得
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val messagesForSelectedDate: StateFlow<List<DiaryMessage>> =
        selectedDate
            .filterNotNull() // nullを除外
            .flatMapLatest { date ->

                // 日付のメッセージ取得
                diaryRepository.getMessagesByDate(date)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )
}


/*
 * CalendarViewModelFactory
 *
 * ViewModel生成用Factory
 * RepositoryをViewModelへ注入するために使用
 */
class CalendarViewModelFactory(

    // Applicationクラス
    private val app: MotionDialyApplication

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // アプリケーションコンテキスト取得
        val context = app.applicationContext

        // DiaryRepository生成
        val diaryRepo = com.kom2.motiondialy.data.repository.DiaryRepository(
            app.database.diaryMessageDao(),
            app.database.dayEmotionDao()
        )

        // SettingsRepository生成
        val settingsRepo = SettingsRepository(app.settingsDataStore)

        // ViewModel生成
        return CalendarViewModel(diaryRepo, settingsRepo) as T
    }
}
