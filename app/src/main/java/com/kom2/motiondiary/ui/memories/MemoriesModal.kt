package com.kom2.motiondiary.ui.memories

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.kom2.motiondiary.R
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.ui.calendar.CalendarViewModel
import com.kom2.motiondiary.ui.calendar.CalendarViewModelFactory
import com.kom2.motiondiary.util.toAppLanguage

/**
 * MemoriesModal
 *
 * 日記メッセージをテキスト検索するモーダル画面。
 * 検索結果として「該当メッセージが存在する日付」を一覧表示する。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoriesModal(
    onDismiss: () -> Unit,
    app: MotionDiaryApplication,
    languageCode: String,
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModelFactory(app))
) {

    val monthlyReflectionCard by viewModel.monthlyReflectionCard.collectAsState()
    val lang = languageCode.toAppLanguage()
    /**
     * 画面レイアウト
     */
    Scaffold(
        topBar = {

            // 上部バー
            TopAppBar(
                title = { Text(if (lang == com.kom2.motiondiary.util.AppLanguage.JA)
                    "月の振り返り" else "Monthly Reflection") },
                // 閉じるボタン
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // TODO:ここにグラフを追加(仮画像追加中）
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sample_emotion_glaph),
                    contentDescription = "感情グラフ",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Image(
                painter = painterResource(id = R.drawable.sample_month),
                contentDescription = "月名",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()   // ← 横幅だけ合わせる
                    .height(48.dp)    // ← 高さを固定（重要）
            )

            Spacer(modifier = Modifier.height(16.dp))

            monthlyReflectionCard?.let { card ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        // 👇 タイトル（固定）
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // コメントだけスクロール
                        Box(
                            modifier = Modifier
                                .heightIn(max = 200.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = card.comment,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}