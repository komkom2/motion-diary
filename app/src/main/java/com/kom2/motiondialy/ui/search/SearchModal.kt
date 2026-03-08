package com.kom2.motiondialy.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kom2.motiondialy.data.repository.DiaryRepository
import com.kom2.motiondialy.util.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
/**
 * SearchModal
 *
 * 日記メッセージをテキスト検索するモーダル画面。
 * 検索結果として「該当メッセージが存在する日付」を一覧表示する。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchModal(
    onDismiss: () -> Unit,                 // モーダルを閉じる処理
    onResultClick: (date: Int) -> Unit,    // 検索結果クリック時（日付へ移動）
    diaryRepository: DiaryRepository       // 日記データ取得用Repository
) {

    // 検索テキスト
    var query by remember { mutableStateOf("") }

    /**
     * 検索結果管理クラス
     * rememberすることで再コンポーズ時に再生成されないようにする
     */
    val searchResults =
        remember(diaryRepository) { SearchResultsHolder(diaryRepository) }

    // 検索結果の日付一覧
    val results by searchResults.results.collectAsState(initial = emptyList())

    /**
     * 画面レイアウト
     */
    Scaffold(
        topBar = {

            // 上部バー
            TopAppBar(
                title = { Text("検索") },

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

            /**
             * 検索入力フィールド
             */
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("テキストで検索") },
                singleLine = true
            )

            /**
             * 検索ボタン
             */
            androidx.compose.material3.Button(
                onClick = { searchResults.search(query) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("検索")
            }

            /**
             * 検索結果一覧
             */
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp)
            ) {

                items(
                    results,
                    key = { it } // 日付をkeyとして使用
                ) { dateInt ->

                    /**
                     * 検索結果の日付表示
                     * タップするとその日の日記へ移動
                     */
                    Text(
                        text = DateUtils.formatDateFull(dateInt),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onResultClick(dateInt)
                            }
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * SearchResultsHolder
 *
 * 検索結果を保持するクラス。
 * Repositoryからデータを取得して
 * 「該当メッセージが存在する日付一覧」を作る。
 */
private class SearchResultsHolder(
    private val repository: DiaryRepository
) {

    // 検索結果の日付リスト
    private val _results = MutableStateFlow<List<Int>>(emptyList())

    // 外部公開用 StateFlow
    val results: StateFlow<List<Int>> = _results.asStateFlow()

    /**
     * テキスト検索処理
     *
     * 1. メッセージ本文検索
     * 2. 該当日付抽出
     * 3. 重複削除
     * 4. 新しい日付順に並び替え
     */
    fun search(query: String) {

        CoroutineScope(Dispatchers.Main).launch {

            val list = withContext(Dispatchers.IO) {

                repository.searchByText(query)

                    // メッセージ → 日付抽出
                    .map { it.date }

                    // 同じ日付の重複削除
                    .distinct()

                    // 新しい日付順
                    .sortedDescending()
            }

            // UI更新
            _results.value = list
        }
    }
}