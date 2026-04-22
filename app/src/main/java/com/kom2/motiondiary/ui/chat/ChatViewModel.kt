package com.kom2.motiondiary.ui.chat

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.data.local.entity.DiaryMessage
import com.kom2.motiondiary.data.repository.DiaryRepository
import com.kom2.motiondiary.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
/*
 * ChatViewModel.kt
 *
 * チャット日記画面で使用するViewModel
 *
 * 主な役割
 * ・メッセージの取得
 * ・メッセージ送信
 * ・メッセージ編集
 * ・メッセージ削除
 * ・その日のメッセージ全削除
 */

class ChatViewModel(

    // 日記データを扱うRepository
    private val diaryRepository: DiaryRepository,

    // Navigationから渡される状態データ
    savedStateHandle: SavedStateHandle

) : ViewModel() {

    /*
     * 表示する日付
     *
     * Navigationの引数から取得
     * 取得できない場合は今日の日付を使用
     */
//    private val date: Int =
//        savedStateHandle.get<Int>("date") ?: DateUtils.todayAsInt()
    private val _selectedDate = MutableStateFlow(
        savedStateHandle.get<Int>("date") ?: DateUtils.todayAsInt()
    )
    val selectedDate: StateFlow<Int> = _selectedDate.asStateFlow()

    /*
     * ViewModel初期化ログ
     */
    init {
        Log.d("ChatVM", "date = ${_selectedDate.value}")    }

    /*
     * この日付のメッセージ一覧
     * DBを監視して自動更新
     */
//    val messages: StateFlow<List<DiaryMessage>> =
//        diaryRepository.getMessagesByDate(date)
//            .stateIn(
//                viewModelScope,
//                SharingStarted.WhileSubscribed(5000),
//                emptyList()
//            )
    val messages: StateFlow<List<DiaryMessage>> =
        selectedDate
            .flatMapLatest { date ->
                diaryRepository.getMessagesByDate(date)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )


 /*
 * 日付変更関数
 */
    fun setDate(date: Int) {
        _selectedDate.value = date
    }

    /*
     * 編集対象メッセージ
     */
    private val _editingMessage = MutableStateFlow<DiaryMessage?>(null)

    // UI公開用StateFlow
    val editingMessage: StateFlow<DiaryMessage?> =
        _editingMessage.asStateFlow()

    /*
     * 削除確認ダイアログ用メッセージ
     */
    private val _showDeleteConfirm = MutableStateFlow<DiaryMessage?>(null)

    val showDeleteConfirm: StateFlow<DiaryMessage?> =
        _showDeleteConfirm.asStateFlow()

    /*
     * 全削除確認ダイアログ表示フラグ
     */
    private val _showDeleteAllConfirm = MutableStateFlow(false)

    val showDeleteAllConfirm: StateFlow<Boolean> =
        _showDeleteAllConfirm.asStateFlow()

    /*
     * 現在の日付取得
     */
    fun getDate(): Int = _selectedDate.value
    /*
     * メッセージ送信
     */
    fun sendMessage(text: String) {

        // 空メッセージは無視
        if (text.isBlank()) return

        viewModelScope.launch {

            // 現在のメッセージ一覧取得
            val list = messages.value

            /*
             * 表示順序を決定
             * 最大sortOrder + 1
             */
            val sortOrder =
                (list.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val currentDate = _selectedDate.value
            // DBへ保存
            diaryRepository.insertMessage(
                DiaryMessage(
                    date = currentDate,
                    text = text.trim(),
                    timestamp = System.currentTimeMillis(),
                    sortOrder = sortOrder
                )
            )
        }
    }

    /*
     * メッセージ編集開始
     */
    fun startEdit(message: DiaryMessage) {
        _editingMessage.value = message
    }

    /*
     * 編集状態クリア
     */
    fun clearEdit() {
        _editingMessage.value = null
    }

    /*
     * メッセージ更新
     */
    fun updateMessage(
        message: DiaryMessage,
        newText: String,
        newTimestamp: Long
    ) {
        viewModelScope.launch {

            // メッセージ内容更新
            diaryRepository.updateMessage(
                message.copy(
                    text = newText,
                    timestamp = newTimestamp
                )
            )

            // 編集状態解除
            _editingMessage.value = null
        }
    }

    /*
     * 削除確認ダイアログ表示
     */
    fun requestDelete(message: DiaryMessage) {
        _showDeleteConfirm.value = message
    }

    /*
     * 削除確認ダイアログ閉じる
     */
    fun clearDeleteConfirm() {
        _showDeleteConfirm.value = null
    }

    /*
     * メッセージ削除確定
     */
    fun confirmDelete(message: DiaryMessage) {
        viewModelScope.launch {

            // DB削除
            diaryRepository.deleteMessage(message.id)

            // ダイアログ閉じる
            _showDeleteConfirm.value = null
        }
    }

    /*
     * 全削除確認ダイアログ表示
     */
    fun requestDeleteAll() {
        _showDeleteAllConfirm.value = true
    }

    /*
     * 全削除ダイアログ閉じる
     */
    fun clearDeleteAllConfirm() {
        _showDeleteAllConfirm.value = false
    }

    /*
     * その日のメッセージをすべて削除
     */
    fun confirmDeleteAll() {
        viewModelScope.launch {

            // 指定日付のメッセージ削除
            diaryRepository.deleteAllMessagesByDate(_selectedDate.value)

            // ダイアログ閉じる
            _showDeleteAllConfirm.value = false
        }
    }
}


/*
 * ChatViewModelFactory
 *
 * ChatViewModel生成用Factory
 * RepositoryとSavedStateHandleをViewModelへ渡す
 */
class ChatViewModelFactory(

    // Applicationクラス
    private val app: MotionDiaryApplication,

    // NavigationのSavedState
    private val savedStateHandle: SavedStateHandle

) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // DiaryRepository生成
        val diaryRepo = DiaryRepository(
            app.database.diaryMessageDao(),
            app.database.dayEmotionDao(),
            app.database.monthlyReflectionDao()
        )

        // ViewModel生成
        return ChatViewModel(
            diaryRepo,
            savedStateHandle
        ) as T
    }
}
