package com.kom2.motiondiary.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.data.local.entity.DayEmotion
import com.kom2.motiondiary.data.local.entity.DiaryMessage
import com.kom2.motiondiary.data.local.entity.MonthlyReflection
import com.kom2.motiondiary.data.repository.DiaryRepository
import com.kom2.motiondiary.data.repository.SettingsRepository
import com.kom2.motiondiary.monthly.MonthlyMoodAnalytics
import com.kom2.motiondiary.monthly.MonthlyReflectionCard
import com.kom2.motiondiary.monthly.MonthlyReflectionPromptBuilder
import com.kom2.motiondiary.monthly.MonthlyReflectionService
import com.kom2.motiondiary.util.DateUtils
import com.kom2.motiondiary.util.DateUtils.toInt
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
/*
 * CalendarViewModel.kt
 *
 * カレンダー画面で使用するViewModel
 *
 * 主な役割
 * ・日付ごとの気分（猫画像インデックス）管理
 * ・選択された日付のメッセージ取得
 * ・設定データ（メインカラー / 言語 / インストール月）の取得
 */

class CalendarViewModel(

    // 日記データを扱うRepository（メッセージ・感情カラー）
    private val diaryRepository: DiaryRepository,

    // 設定データを扱うRepository（テーマカラー / 言語 / インストール日）
    private val settingsRepository: SettingsRepository,

    // 月次振り返りAPI呼び出し
    private val monthlyReflectionService: MonthlyReflectionService = MonthlyReflectionService()

) : ViewModel() {
    private val previousMonth: YearMonth = YearMonth.now().minusMonths(1)
    private val previousMonthInt: Int = DateUtils.run { previousMonth.toInt() }
    private var requestedMonthlyReflection = false

    /*
     * 日付ごとの気分インデックス（0..4）を保持する Map
     * key: 日付、value: NekoEmotionImages.orderedResIds のインデックス
     */
    private val emotionsMap = MutableStateFlow<Map<Int, Int>>(emptyMap())

    // カレンダーで選択された日付
    private val selectedDate = MutableStateFlow<Int?>(null)

    /** 日付 → 気分インデックス（不正な旧データは無視） */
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

    val monthlyReflectionCard: StateFlow<MonthlyReflectionCard?> =
        diaryRepository.getMonthlyReflection(previousMonthInt)
            .map { reflection -> reflection?.toCard(previousMonth) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )

    /*
     * 初期化処理
     * DBからすべての気分を取得して Map へ（0..4 以外は旧カラー保存などのため除外）
     */
    init {
        viewModelScope.launch {

            // DBのDayEmotion一覧を監視
            diaryRepository.getAllEmotions().collect { list ->

                val maxIndex = NekoEmotionImages.count - 1
                emotionsMap.value = list
                    .filter { it.colorInt in 0..maxIndex }
                    .associate { it.date to it.colorInt }
            }
        }

        ensurePreviousMonthReflection()
    }

    /**
     * 日付の気分（画像インデックス 0..4）を保存
     */
    fun saveEmotion(date: Int, emotionIndex: Int) {
        viewModelScope.launch {
            val maxIndex = NekoEmotionImages.count - 1
            if (emotionIndex !in 0..maxIndex) return@launch
            diaryRepository.saveEmotion(
                DayEmotion(
                    date = date,
                    colorInt = emotionIndex
                )
            )
        }
    }

    /*
     * 日付の気分削除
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

    private fun ensurePreviousMonthReflection() {
        if (requestedMonthlyReflection) return
        requestedMonthlyReflection = true

        viewModelScope.launch {
            val existing = diaryRepository.findMonthlyReflection(previousMonthInt)
            if (existing != null) return@launch

            val emotions = diaryRepository.getAllEmotions().first()
            val payload = MonthlyMoodAnalytics.buildPayload(previousMonth, emotions)
            if (payload.moodSummary.total() == 0) return@launch

            val persona = settingsRepository.persona.first()
            val language = settingsRepository.language.first()

            val prompt = MonthlyReflectionPromptBuilder.buildPrompt(
                previousMonth,
                payload,
                persona,
                language
            )
            val comment = monthlyReflectionService.requestComment(prompt, payload) ?: return@launch

            diaryRepository.saveMonthlyReflection(
                MonthlyReflection(
                    yearMonth = previousMonthInt,
                    prompt = prompt,
                    sourceJson = monthlyReflectionService.toJson(payload),
                    comment = comment,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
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

    private fun MonthlyReflection.toCard(yearMonth: YearMonth): MonthlyReflectionCard {
        return MonthlyReflectionCard(
            title = "${yearMonth.year}年${yearMonth.monthValue}月",
            comment = comment
        )
    }
}


/*
 * CalendarViewModelFactory
 *
 * ViewModel生成用Factory
 * RepositoryをViewModelへ注入するために使用
 */
class CalendarViewModelFactory(

    // Applicationクラス
    private val app: MotionDiaryApplication

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // DiaryRepository生成
        val diaryRepo = com.kom2.motiondiary.data.repository.DiaryRepository(
            app.database.diaryMessageDao(),
            app.database.dayEmotionDao(),
            app.database.monthlyReflectionDao()
        )

        // SettingsRepository生成
        val settingsRepo = SettingsRepository(app.settingsDataStore)

        // ViewModel生成
        return CalendarViewModel(diaryRepo, settingsRepo) as T
    }
}
