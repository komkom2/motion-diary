package com.kom2.motiondialy.ui.chat

import androidx.compose.runtime.Composable
import com.kom2.motiondialy.MotionDialyApplication
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondialy.data.local.entity.DiaryMessage
import com.kom2.motiondialy.util.DateUtils

@Composable
fun PastChatContent(
    date: Int,
    messages: List<DiaryMessage>,
    app: MotionDialyApplication,
    languageCode: String
) {
    val viewModel: ChatViewModel = viewModel(
        key = "past_$date",
        factory = ChatViewModelFactory(
            app,
            SavedStateHandle(mapOf("date" to date))
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.6f) // ← 画面60%
            .padding(16.dp)
    ) {

        Text(
            text = DateUtils.formatDateFull(date),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (messages.isEmpty()) {
            Text("この日の記録はありません")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        onClick = {},
                        onLongClick = {}
                    )
                }
            }
        }
    }
}