package com.kom2.motiondiary.ui.chat

import androidx.compose.runtime.Composable
import com.kom2.motiondiary.MotionDiaryApplication
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondiary.data.local.entity.DiaryMessage
import com.kom2.motiondiary.util.DateUtils
/**
 * PastChatContent
 *
 * 過去の日付の日記メッセージを表示するUI。
 *
 * カレンダーなどから日付を選択したときに、
 * その日のメッセージ一覧を表示するために使われる。
 */
@Composable
fun PastChatContent(
    date: Int,                       // 表示対象の日付（YYYYMMDD）
    messages: List<DiaryMessage>,   // その日のメッセージ一覧
    app: MotionDiaryApplication,    // Application
    languageCode: String,            // 現在の言語コード
    onOpenChatClick: (Int) -> Unit
) {

    /**
     * ChatViewModel取得
     *
     * key に日付を含めることで、
     * 日付ごとに別の ViewModel インスタンスを持てる。
     */
    val viewModel: ChatViewModel = viewModel(
        key = "past_$date",
        factory = ChatViewModelFactory(
            app,
            SavedStateHandle(mapOf("date" to date))
        )
    )

    /**
     * 画面レイアウト
     */
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.4f) // 画面高さの60%だけ使用
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onOpenChatClick(date) }) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open Chat")
            }

            Text(
                text = DateUtils.formatDateFull(date),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // メッセージが無い場合
        if (messages.isEmpty()) {

            Text("この日の記録はありません")

        } else {

            /**
             * メッセージ一覧
             * LazyColumnでスクロール可能にする
             */
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {

                /**
                 * 各メッセージをチャットバブルとして表示
                 */
                items(
                    messages,
                    key = { it.id } // Composeの差分更新最適化
                ) { msg ->

                    ChatBubble(
                        message = msg,
                        showActionMenu = false,
                        onTap = {},
                        onMenuDismiss = {},
                        onEditClick = {},
                        onDeleteClick = {},
                        onLongClick = {}   // 長押し処理（現在未使用）
                    )
                }
            }
        }
    }
}