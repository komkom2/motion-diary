package com.kom2.motiondialy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.kom2.motiondialy.data.datastore.SettingsDataStore
/**
 * ダークテーマ用のデフォルトカラースキーム
 * Material3 の darkColorScheme をベースに設定している
 */
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,      // メインカラー
    secondary = PurpleGrey80,// セカンダリカラー
    tertiary = Pink80        // アクセントカラー
)

/**
 * ライトテーマ用のデフォルトカラースキーム
 */
private val LightColorScheme = lightColorScheme(
    primary = Purple40,      // メインカラー
    secondary = PurpleGrey40,// セカンダリカラー
    tertiary = Pink40        // アクセントカラー
)

/**
 * アプリ全体のテーマを定義するComposable
 *
 * @param darkTheme ダークモードかどうか
 * @param mainColor ユーザーが選択したメインカラー（未指定の場合はデフォルト）
 * @param content テーマを適用するUI
 */
@Composable
fun MotionDialyTheme(
    darkTheme: Boolean,
    mainColor: Color? = null,
    content: @Composable () -> Unit
) {

    // メインカラー
    // ユーザー設定がある場合はそれを使用
    // 無い場合はデフォルトカラーを使用
    val primary = mainColor ?: if (darkTheme) Purple80 else Purple40

    // 背景色（白 / 黒）
    val backgroundColor = if (darkTheme) Color.Black else Color.White

    // 現在のテーマ状態をグローバルに保存
    AppThemeState.isDark = darkTheme

    // カラースキーム生成
    val colorScheme = when {

        // ダークテーマ
        darkTheme -> DarkColorScheme.copy(
            primary = primary,
            background = backgroundColor,
            surface = backgroundColor
        )

        // ライトテーマ
        else -> LightColorScheme.copy(
            primary = primary,
            background = backgroundColor,
            surface = backgroundColor
        )
    }

    // MaterialTheme適用
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * SettingsDataStoreの設定を元に
 * テーマを自動適用するラッパーComposable
 *
 * DataStoreの値を監視し、
 * 設定が変更されたらテーマも自動更新される
 */
@Composable
fun MotionDialyThemeWithSettings(
    settingsDataStore: SettingsDataStore,
    content: @Composable () -> Unit
) {

    // 背景モード設定（0 = ライト / 1 = ダーク）
    val bgMode by settingsDataStore.backgroundMode.collectAsState(initial = null)

    // メインカラー（ColorInt）
    val mainInt by settingsDataStore.mainColor.collectAsState(initial = null)

    // ColorInt → Compose Colorへ変換
    val mainColor = mainInt?.let { Color(it) }

    // ダークテーマ判定
    val darkTheme = (bgMode ?: 0) == 1

    // 実際のテーマを適用
    MotionDialyTheme(
        darkTheme = darkTheme,
        mainColor = mainColor,
        content = content
    )
}

/**
 * アプリのテーマ状態を保持するオブジェクト
 *
 * 現在ダークモードかどうかを
 * グローバルに参照できるようにしている
 */
object AppThemeState {

    // ダークモード状態
    var isDark by mutableStateOf(false)

}