package com.kom2.motiondialy.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.util.AppLanguage
import com.kom2.motiondialy.util.toAppLanguage
/*
 * SettingsScreen.kt
 *
 * アプリの設定画面
 *
 * 主な機能
 * ・テーマカラー変更画面への遷移
 * ・アプリの言語切り替え（日本語 / 英語）
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(

    // カラー変更画面へ遷移する処理
    onColorChangeClick: () -> Unit,

    // 前の画面へ戻る処理
    onNavigateBack: () -> Unit,

    // Applicationクラス（DataStore / Databaseアクセス用）
    app: MotionDialyApplication,

    // 現在の言語コード
    languageCode: String,

    // Settings用ViewModel
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(app))
) {

    // 言語コードをAppLanguage enumへ変換
    val lang = languageCode.toAppLanguage()

    // 現在保存されている言語設定
    val currentLanguage by viewModel.language.collectAsState()

    // 言語選択ダイアログ表示フラグ
    var showLanguageDialog by remember { mutableStateOf(false) }

    Scaffold(

        // 上部のアプリバー
        topBar = {
            TopAppBar(

                // タイトル（言語によって切替）
                title = { Text(if (lang == AppLanguage.JA) "設定" else "Settings") },

                // 戻るボタン
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        // 設定項目リスト
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            /*
             * カラー変更メニュー
             * タップするとColorChangeScreenへ遷移
             */
            ListItem(
                headlineContent = {
                    Text(if (lang == AppLanguage.JA) "カラー変更" else "Color")
                },
                leadingContent = {
                    Icon(Icons.Default.Palette, contentDescription = null)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onColorChangeClick)
            )

            /*
             * 言語切り替えメニュー
             * タップすると言語選択ダイアログを表示
             */
            ListItem(
                headlineContent = {
                    Text(if (lang == AppLanguage.JA) "言語切り替え" else "Language")
                },

                // 現在選択されている言語を表示
                supportingContent = {
                    val current = currentLanguage.toAppLanguage()
                    Text(if (current == AppLanguage.JA) "日本語" else "English")
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLanguageDialog = true }
            )
        }
    }

    /*
     * 言語選択ダイアログ
     */
    if (showLanguageDialog) {
        AlertDialog(

            // ダイアログ外タップで閉じる
            onDismissRequest = { showLanguageDialog = false },

            // タイトル
            title = { Text(if (lang == AppLanguage.JA) "言語" else "Language") },

            text = {

                Column {

                    /*
                     * 日本語選択
                     */
                    ListItem(
                        headlineContent = { Text("日本語") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                // 言語を日本語に変更
                                viewModel.setLanguage(AppLanguage.JA.code)

                                // ダイアログ閉じる
                                showLanguageDialog = false
                            }
                    )

                    /*
                     * 英語選択
                     */
                    ListItem(
                        headlineContent = { Text("English") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                // 言語を英語に変更
                                viewModel.setLanguage(AppLanguage.EN.code)

                                // ダイアログ閉じる
                                showLanguageDialog = false
                            }
                    )
                }
            },

            // 閉じるボタン
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(if (lang == AppLanguage.JA) "閉じる" else "Close")
                }
            },

            dismissButton = null
        )
    }
}
