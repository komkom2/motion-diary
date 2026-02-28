package com.kom2.motiondialy.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val backgroundMode: StateFlow<Int?> = settingsRepository.backgroundMode.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )
    val mainColor: StateFlow<Int?> = settingsRepository.mainColor.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )
    val language: StateFlow<String?> = settingsRepository.language.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    fun setBackgroundMode(value: Int) {
        viewModelScope.launch {
            settingsRepository.setBackgroundMode(value)
        }
    }

    fun setMainColor(value: Int) {
        viewModelScope.launch {
            settingsRepository.setMainColor(value)
        }
    }

    fun setLanguage(value: String) {
        viewModelScope.launch {
            settingsRepository.setLanguage(value)
        }
    }
}

class SettingsViewModelFactory(
    private val app: MotionDialyApplication
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = SettingsRepository(app.settingsDataStore)
        return SettingsViewModel(repo) as T
    }
}
