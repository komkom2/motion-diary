package com.kom2.motiondiary.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.util.AppLanguage
import com.kom2.motiondiary.util.toAppLanguage
/**
 * カラーピッカーで表示する色一覧
 * HSVベースで色相を一周させつつ、少しだけ彩度・明度違いを入れている
 */
private val PickerColors = listOf(
    Color(0xFFEF5350), // soft red（やや柔らかい赤）
    Color(0xFFEC407A), // pink（ピンク）
    Color(0xFFAB47BC), // purple（紫）
    Color(0xFF7E57C2), // deep purple（濃い紫）
    Color(0xFF5C6BC0), // indigo（インディゴ）
    Color(0xFF42A5F5), // blue（青）
    Color(0xFF29B6F6), // light blue（明るい青）
    Color(0xFF26C6DA), // cyan（水色）
    Color(0xFF26A69A), // teal（ティール）
    Color(0xFF66BB6A), // green（緑）
    Color(0xFF9CCC65), // light green（明るい緑）
    Color(0xFFD4E157), // lime（ライム）
    Color(0xFFFFCA28), // amber（アンバー）
    Color(0xFFFFA726), // orange（オレンジ）
    Color(0xFFFF7043), // deep orange（濃いオレンジ）
    Color(0xFF8D6E63), // brown（茶色）
    Color(0xFFB0BEC5)  // blue grey（青みグレー）
)

/**
 * Material3 の実験APIを使用するためのOptIn
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorChangeScreen(
    onNavigateBack: () -> Unit, // 戻るボタンが押された時の処理
    app: MotionDiaryApplication, // Applicationクラス
    languageCode: String, // 現在の言語コード
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(app)) // Settings用ViewModel
) {
    // 現在のメインカラーをViewModelから取得（Stateとして監視）
    val currentMain by viewModel.mainColor.collectAsState()

    // 背景モード（白 / 黒）
    val bgMode by viewModel.backgroundMode.collectAsState()

    // 言語コード → アプリ内部の言語enumへ変換
    val lang = languageCode.toAppLanguage()

    Scaffold(
        // 画面上部のアプリバー
        topBar = {
            TopAppBar(
                title = {
                    Text(if (lang == AppLanguage.JA) "カラー変更" else "Colors")
                },
                navigationIcon = {
                    // 戻るボタン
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

        // メインレイアウト
        Column(
            Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(16.dp)
        ) {

            // ---------- 背景モード ----------
            Text(
                if (lang == AppLanguage.JA) "背景" else "Background",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            BackgroundModeToggle(
                selectedMode = bgMode ?: 0, // nullの場合は白
                onSelect = { viewModel.setBackgroundMode(it) }, // 選択時に保存
                language = lang
            )

            // ---------- メインカラー ----------
            Text(
                if (lang == AppLanguage.JA) "メイン色" else "Accent",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )

            ColorPickerRow(
                currentColorInt = currentMain, // 現在選択されている色
                onColorSelected = { viewModel.setMainColor(it) } // 色選択時に保存
            )
        }
    }
}

/**
 * 背景モード切替UI（白 / 黒）
 */
@Composable
private fun BackgroundModeToggle(
    selectedMode: Int, // 現在の背景モード
    onSelect: (Int) -> Unit, // モード選択時の処理
    language: AppLanguage // 表示言語
) {

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // 白モード
        FilterChip(
            selected = selectedMode == 0,
            onClick = { onSelect(0) },
            label = {
                Text(if (language == AppLanguage.JA) "白" else "White")
            }
        )

        // 黒モード
        FilterChip(
            selected = selectedMode == 1,
            onClick = { onSelect(1) },
            label = {
                Text(if (language == AppLanguage.JA) "黒" else "Black")
            }
        )
    }
}

/**
 * 横スクロール型のカラーピッカー
 */
@Composable
private fun ColorPickerRow(
    currentColorInt: Int?, // 現在選択されている色
    onColorSelected: (Int) -> Unit // 色が選ばれたときの処理
) {

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // PickerColorsの色を順番に表示
        itemsIndexed(PickerColors) { _, color ->

            // Compose Color → AndroidのIntカラーへ変換
            val colorInt = color.toArgb()

            // 現在選択されているか判定
            val selected = currentColorInt == colorInt

            Box(
                modifier = Modifier
                    .size(48.dp) // 円のサイズ
                    .clip(CircleShape) // 円形にする
                    .background(color) // 色表示
                    .clickable { onColorSelected(colorInt) }, // タップで色変更
                contentAlignment = Alignment.Center
            ) {

                // 選択中の色の場合は半透明の白を重ねて表示
                if (selected) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Color.White.copy(alpha = 0.5f)
                            )
                    )
                }
            }
        }
    }
}
