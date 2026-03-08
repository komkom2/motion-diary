package com.kom2.motiondialy.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.data.local.entity.DayEmotion
import com.kom2.motiondialy.data.local.entity.DiaryMessage
import com.kom2.motiondialy.data.repository.DiaryRepository
import com.kom2.motiondialy.data.repository.SettingsRepository
import com.kom2.motiondialy.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalendarViewModel(
    private val diaryRepository: DiaryRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val emotionsMap = MutableStateFlow<Map<Int, Int>>(emptyMap())
    private val selectedDate = MutableStateFlow<Int?>(null)

    val emotions: StateFlow<Map<Int, Int>> = emotionsMap.asStateFlow()

    val mainColor: StateFlow<Int?> = settingsRepository.mainColor.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    val installYearMonth: StateFlow<Int?> = settingsRepository.installYearMonth.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    val language: StateFlow<String?> = settingsRepository.language.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    init {
        viewModelScope.launch {
            diaryRepository.getAllEmotions().collect { list ->
                emotionsMap.value = list.associate { it.date to it.colorInt }
            }
        }
    }

    fun saveEmotion(date: Int, colorInt: Int) {
        viewModelScope.launch {
            diaryRepository.saveEmotion(DayEmotion(date = date, colorInt = colorInt))
        }
    }

    fun clearEmotion(date: Int) {
        viewModelScope.launch {
            diaryRepository.deleteEmotion(date)
        }
    }

    fun selectDate(date: Int) {
        selectedDate.value = date
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val messagesForSelectedDate: StateFlow<List<DiaryMessage>> =
        selectedDate
            .filterNotNull()
            .flatMapLatest { date ->
                diaryRepository.getMessagesByDate(date)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )
}

class CalendarViewModelFactory(
    private val app: MotionDialyApplication
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val context = app.applicationContext
        val diaryRepo = com.kom2.motiondialy.data.repository.DiaryRepository(
            app.database.diaryMessageDao(),
            app.database.dayEmotionDao()
        )
        val settingsRepo = SettingsRepository(app.settingsDataStore)
        return CalendarViewModel(diaryRepo, settingsRepo) as T
    }
}
