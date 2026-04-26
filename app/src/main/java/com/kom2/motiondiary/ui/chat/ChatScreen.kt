package com.kom2.motiondiary.ui.chat

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.data.local.entity.DiaryMessage
import com.kom2.motiondiary.ui.theme.AppThemeState
import com.kom2.motiondiary.util.DateUtils
import com.kom2.motiondiary.util.toAppLanguage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/*
 * ChatScreen.kt
 *
 * 日記をチャット形式で記録する画面
 *
 * 主な機能
 * ・メッセージ表示
 * ・メッセージ送信
 * ・メッセージ編集
 * ・メッセージ削除
 * ・その日のメッセージ全削除
 * ・最新メッセージへ自動スクロール
 */
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/*
 * ChatScreen
 *
 * チャット日記のメインUI
 *
 * date          : 表示する日付
 * onSearchClick : 検索ボタン押下
 * app           : Application（DB / DataStoreアクセス）
 * backStackEntry: Navigationの状態
 * languageCode  : 言語設定
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    date: Int,
    onSearchClick: () -> Unit,
    app: MotionDiaryApplication,
    backStackEntry: NavBackStackEntry,
    languageCode: String,
    /*
     * ChatViewModel
     *
     * 日付ごとにViewModelを分けるため
     * key = "chat_$date" を使用
     */
    viewModel: ChatViewModel = viewModel(
        viewModelStoreOwner = backStackEntry,
        factory = ChatViewModelFactory(app, backStackEntry.savedStateHandle)
    )
) {
    val messages by viewModel.messages.collectAsState()

    // 日付同期
    LaunchedEffect(date) {
        viewModel.setDate(date)
    }

// 長押しでメニュー表示中のメッセージ
    var selectedMessage by remember { mutableStateOf<DiaryMessage?>(null) }

// メッセージリストのスクロール状態
    val listState = rememberLazyListState()

// 編集対象メッセージ
    val editingMessage by viewModel.editingMessage.collectAsState()

// 削除確認ダイアログ
    val showDeleteConfirm by viewModel.showDeleteConfirm.collectAsState()

// 全削除確認ダイアログ
    val showDeleteAllConfirm by viewModel.showDeleteAllConfirm.collectAsState()

    Scaffold(
        topBar = {
            val selectedDate by viewModel.selectedDate.collectAsState()

            TopAppBar(
                title = { Text(DateUtils.formatDateFull(selectedDate)) },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { viewModel.requestDeleteAll() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete all")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    selectedMessage = null
                }
        ) {
            Column(Modifier.fillMaxSize()) {
                val messages by viewModel.messages.collectAsState()
                val selectedDate by viewModel.selectedDate.collectAsState()

                LaunchedEffect(date) {
                    viewModel.setDate(date)
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(
                            message = msg,
                            showActionMenu = selectedMessage?.id == msg.id,
                            onTap = { selectedMessage = null },
                            onMenuDismiss = { selectedMessage = null },
                            onEditClick = {
                                selectedMessage = null
                                viewModel.startEdit(msg)
                            },
                            onDeleteClick = {
                                selectedMessage = null
                                viewModel.requestDelete(msg)
                            },
                            onLongClick = {
                                selectedMessage = msg
                            }
                        )
                    }
                }

                ChatInputBar(
                    languageCode = languageCode,
                    onSend = { text -> viewModel.sendMessage(text) }
                )
            }
        }
    }

    editingMessage?.let { msg ->
        EditMessageModal(
            message = msg,
            languageCode = languageCode,
            onDismiss = { viewModel.clearEdit() },
            onSave = { newText, newTimestamp ->
                viewModel.updateMessage(msg, newText, newTimestamp)
            }
        )
    }

    showDeleteConfirm?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.clearDeleteConfirm() },
            title = { Text("削除") },
            text = { Text("このつぶやきを削除しますか？") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmDelete(msg) }) {
                    Text("削除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearDeleteConfirm() }) {
                    Text("キャンセル")
                }
            }
        )
    }

    if (showDeleteAllConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.clearDeleteAllConfirm() },
            title = { Text("全部削除") },
            text = { Text("この日のつぶやきをすべて削除しますか？") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmDeleteAll() }) {
                    Text("削除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearDeleteAllConfirm() }) {
                    Text("キャンセル")
                }
            }
        )
    }

}

/*
 * ChatBubble
 *
 * チャットメッセージの吹き出しUI
 *
 * message      : 表示メッセージ
 * onClick      : タップ（編集）
 * onLongClick  : 長押し（メニュー）
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatBubble(
    message: DiaryMessage,
    showActionMenu: Boolean,
    onTap: () -> Unit,
    onMenuDismiss: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    val isDark = AppThemeState.isDark

    val bubbleColor =
        if (isDark) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.Bottom
    ) {

        // 時間（左下）
        Text(
            text = formatTimestamp(message.timestamp),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(end = 6.dp, bottom = 4.dp)
        )

        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier
                    .widthIn(max = screenWidth * 0.8f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bubbleColor)
                    .combinedClickable(
                        onClick = onTap,
                        onLongClick = onLongClick
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            DropdownMenu(
                expanded = showActionMenu,
                onDismissRequest = onMenuDismiss,
                shape = RoundedCornerShape(14.dp),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        modifier = Modifier.size(30.dp),
                        onClick = onEditClick
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "編集",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        modifier = Modifier.size(30.dp),
                        onClick = onDeleteClick
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "削除",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/*
 * ChatInputBar
 *
 * メッセージ入力UI
 *
 * ・テキスト入力
 * ・送信ボタン
 */
@Composable
private fun ChatInputBar(
    onSend: (String) -> Unit,
    languageCode: String
) {
    var text by remember { mutableStateOf("") }

    //val isDark = isSystemInDarkTheme()

    val isDark = AppThemeState.isDark

    val fieldColor =
        if (isDark) Color.White
        else Color(0xFFF2F2F2)

    val lang = languageCode.toAppLanguage()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {

        TextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(if (lang == com.kom2.motiondiary.util.AppLanguage.JA)
                "テキストを入力" else "Write something…") },
            maxLines = 4,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(28.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = fieldColor,
                unfocusedContainerColor = fieldColor,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable {
                    if (text.isNotBlank()) {
                        onSend(text)
                        text = ""
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send",
                tint = Color.White
            )
        }
    }
}

/*
 * EditMessageModal
 *
 * メッセージ編集ダイアログ
 */
@Composable
private fun EditMessageModal(
    message: DiaryMessage,
    languageCode: String,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var text by remember(message.id) { mutableStateOf(message.text) }
    var timestampMs by remember(message.id) { mutableLongStateOf(message.timestamp) }
    // 言語コードをアプリ用のLanguage型に変換
    val lang = languageCode.toAppLanguage()

    AlertDialog(

        onDismissRequest = onDismiss,
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(text, timestampMs) }) {
                Text(if (lang == com.kom2.motiondiary.util.AppLanguage.JA)
                    "更新" else "update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (lang == com.kom2.motiondiary.util.AppLanguage.JA)
                    "キャンセル" else "cancel")
            }
        }
    )
}

/*
 * タイムスタンプ（ミリ秒）をチャット表示用の時刻に変換する
 *
 * 例
 * 1741448165123 → "21:36"
 *
 * timestampMs : DBに保存されているUnixTime（ミリ秒）
 */
private fun formatTimestamp(timestampMs: Long): String {
    return try {
        Instant.ofEpochMilli(timestampMs)
            .atZone(ZoneId.systemDefault())
            .format(timeFormatter)
    } catch (e: Exception) {
        ""
    }
}
