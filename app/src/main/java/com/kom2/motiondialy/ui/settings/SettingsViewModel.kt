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

    val backgroundColor: StateFlow<Int?> = settingsRepository.backgroundColor.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )
    val mainColor: StateFlow<Int?> = settingsRepository.mainColor.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    fun setBackgroundColor(value: Int) {
        viewModelScope.launch {
            settingsRepository.setBackgroundColor(value)
        }
    }

    fun setMainColor(value: Int) {
        viewModelScope.launch {
            settingsRepository.setMainColor(value)
        }
    }
}

class SettingsViewModelFactory(
    private val app: MotionDialyApplication
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val context = app.applicationContext
        val repo = SettingsRepository(com.kom2.motiondialy.data.datastore.SettingsDataStore(context))
        return SettingsViewModel(repo) as T
    }
}
