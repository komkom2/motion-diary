package com.kom2.motiondialy.ui.chat

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.data.local.entity.DiaryMessage
import com.kom2.motiondialy.util.DateUtils
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    date: Int,
    onNavigateBack: () -> Unit,
    onSearchClick: () -> Unit,
    app: MotionDialyApplication,
    backStackEntry: NavBackStackEntry,
    languageCode: String,
    viewModel: ChatViewModel = viewModel(
        viewModelStoreOwner = backStackEntry,
        factory = ChatViewModelFactory(app, backStackEntry.savedStateHandle)
    )
) {
    val messages by viewModel.messages.collectAsState()
    val editingMessage by viewModel.editingMessage.collectAsState()
    val showDeleteConfirm by viewModel.showDeleteConfirm.collectAsState()
    val showDeleteAllConfirm by viewModel.showDeleteAllConfirm.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(DateUtils.formatDateFull(date)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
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
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        onClick = { viewModel.startEdit(msg) },
                        onLongClick = { viewModel.requestDelete(msg) }
                    )
                }
            }
            ChatInputBar(onSend = { text -> viewModel.sendMessage(text) })
        }
    }

    editingMessage?.let { msg ->
        EditMessageModal(
            message = msg,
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
            text = { Text("このメッセージを削除しますか？") },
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
            text = { Text("この日のメッセージをすべて削除しますか？") },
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatBubble(
    message: DiaryMessage,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = formatTimestamp(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(onSend: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("メッセージ") },
            maxLines = 4
        )
        Button(
            onClick = {
                onSend(text)
                text = ""
            },
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Text("送信")
        }
    }
}

@Composable
private fun EditMessageModal(
    message: DiaryMessage,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var text by remember(message.id) { mutableStateOf(message.text) }
    var timestampMs by remember(message.id) { mutableLongStateOf(message.timestamp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("編集") },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("テキスト") },
                    minLines = 2
                )
                OutlinedTextField(
                    value = formatTimestamp(timestampMs),
                    onValueChange = { },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    label = { Text("時刻") },
                    readOnly = true
                )
                TextButton(onClick = { timestampMs = System.currentTimeMillis() }) {
                    Text("現在時刻に設定")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(text, timestampMs) }) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("キャンセル")
            }
        }
    )
}

private fun formatTimestamp(timestampMs: Long): String {
    return try {
        Instant.ofEpochMilli(timestampMs)
            .atZone(ZoneId.systemDefault())
            .format(timeFormatter)
    } catch (e: Exception) {
        ""
    }
}
