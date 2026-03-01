package com.kom2.motiondialy.ui.chat

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.data.local.entity.DiaryMessage
import com.kom2.motiondialy.data.repository.DiaryRepository
import com.kom2.motiondialy.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    private val diaryRepository: DiaryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val date: Int = savedStateHandle.get<Int>("date") ?: DateUtils.todayAsInt()

    init {
        Log.d("ChatVM", "date = $date")
    }

    val messages: StateFlow<List<DiaryMessage>> = diaryRepository.getMessagesByDate(date)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _editingMessage = MutableStateFlow<DiaryMessage?>(null)
    val editingMessage: StateFlow<DiaryMessage?> = _editingMessage.asStateFlow()

    private val _showDeleteConfirm = MutableStateFlow<DiaryMessage?>(null)
    val showDeleteConfirm: StateFlow<DiaryMessage?> = _showDeleteConfirm.asStateFlow()

    private val _showDeleteAllConfirm = MutableStateFlow(false)
    val showDeleteAllConfirm: StateFlow<Boolean> = _showDeleteAllConfirm.asStateFlow()

    fun getDate(): Int = date

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val list = messages.value
            val sortOrder = (list.maxOfOrNull { it.sortOrder } ?: -1) + 1
            diaryRepository.insertMessage(
                DiaryMessage(
                    date = date,
                    text = text.trim(),
                    timestamp = System.currentTimeMillis(),
                    sortOrder = sortOrder
                )
            )
        }
    }

    fun startEdit(message: DiaryMessage) {
        _editingMessage.value = message
    }

    fun clearEdit() {
        _editingMessage.value = null
    }

    fun updateMessage(message: DiaryMessage, newText: String, newTimestamp: Long) {
        viewModelScope.launch {
            diaryRepository.updateMessage(message.copy(text = newText, timestamp = newTimestamp))
            _editingMessage.value = null
        }
    }

    fun requestDelete(message: DiaryMessage) {
        _showDeleteConfirm.value = message
    }

    fun clearDeleteConfirm() {
        _showDeleteConfirm.value = null
    }

    fun confirmDelete(message: DiaryMessage) {
        viewModelScope.launch {
            diaryRepository.deleteMessage(message.id)
            _showDeleteConfirm.value = null
        }
    }

    fun requestDeleteAll() {
        _showDeleteAllConfirm.value = true
    }

    fun clearDeleteAllConfirm() {
        _showDeleteAllConfirm.value = false
    }

    fun confirmDeleteAll() {
        viewModelScope.launch {
            diaryRepository.deleteAllMessagesByDate(date)
            _showDeleteAllConfirm.value = false
        }
    }
}

class ChatViewModelFactory(
    private val app: MotionDialyApplication,
    private val savedStateHandle: SavedStateHandle
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val diaryRepo = DiaryRepository(
            app.database.diaryMessageDao(),
            app.database.dayEmotionDao()
        )
        return ChatViewModel(diaryRepo, savedStateHandle) as T
    }
}
