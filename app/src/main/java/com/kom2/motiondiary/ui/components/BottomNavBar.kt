package com.kom2.motiondiary.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.kom2.motiondiary.navigation.Routes
import com.kom2.motiondiary.util.toAppLanguage
import com.kom2.motiondiary.util.DateUtils
/**
 * BottomNavBar
 *
 * アプリ下部に表示されるナビゲーションバー。
 *
 * 画面遷移先
 * ・カレンダー
 * ・チャット（今日）
 * ・設定
 */
@Composable
fun BottomNavBar(
    navController: NavController, // 画面遷移を管理するNavController
    currentRoute: String?,        // 現在表示中のルート
    languageCode: String          // 言語コード（ja / en）
) {

    // 言語コードをアプリ用のLanguage型に変換
    val lang = languageCode.toAppLanguage()

    /**
     * ナビゲーションバーに表示する項目一覧
     */
    val items = listOf(

        // カレンダー
        NavItem(
            label = if (lang == com.kom2.motiondiary.util.AppLanguage.JA)
                "カレンダー" else "Calendar",
            route = Routes.CALENDAR,
            icon = Icons.Default.CalendarMonth
        ),

        // チャット（今日の日付）
        NavItem(
            label = if (lang == com.kom2.motiondiary.util.AppLanguage.JA)
                "チャット" else "Chat",
            route = Routes.chat(DateUtils.todayAsInt()),
            icon = Icons.Default.Chat
        ),

        // 設定画面
        NavItem(
            label = if (lang == com.kom2.motiondiary.util.AppLanguage.JA)
                "設定" else "Settings",
            route = Routes.SETTINGS,
            icon = Icons.Default.Settings
        )
    )

    /**
     * 現在選択されているナビゲーションか判定する関数
     */
    val isSelected: (String) -> Boolean = { route ->
        when {

            // 完全一致
            currentRoute == route -> true

            // カレンダー画面
            route == Routes.CALENDAR ->
                currentRoute == Routes.CALENDAR

            // チャット画面（chat/xxxx のようなルート）
            route.startsWith("chat") ->
                currentRoute?.startsWith("chat") == true

            // 設定画面（カラー変更画面も含む）
            route == Routes.SETTINGS ->
                currentRoute == Routes.SETTINGS ||
                        currentRoute == Routes.COLOR_CHANGE

            else -> false
        }
    }

    /**
     * Material3 NavigationBar
     * 画面下のナビゲーションUI
     */
    NavigationBar {

        // 各ナビゲーション項目を表示
        items.forEach { item ->

            val selected = isSelected(item.route)

            NavigationBarItem(

                // アイコン
                icon = {
                    Icon(item.icon, contentDescription = item.label)
                },

                // ラベル
                label = {
                    Text(item.label)
                },

                // 選択状態
                selected = selected,

                // タップ時の画面遷移
                onClick = {

                    // 既に選択中なら遷移しない
                    if (!selected) {

                        navController.navigate(item.route) {

                            // カレンダーをルートとして履歴整理
                            popUpTo(Routes.CALENDAR) {
                                saveState = true
                            }

                            // 同じ画面の多重生成防止
                            launchSingleTop = true

                            // 画面状態復元
                            restoreState = true
                        }
                    }
                },

                /**
                 * アイコンやテキストのカラー設定
                 */
                colors = NavigationBarItemDefaults.colors(

                    // 選択インジケータ色
                    indicatorColor =
                        androidx.compose.material3.MaterialTheme
                            .colorScheme.primaryContainer,

                    // 選択アイコン色
                    selectedIconColor =
                        androidx.compose.material3.MaterialTheme
                            .colorScheme.primary,

                    // 選択テキスト色
                    selectedTextColor =
                        androidx.compose.material3.MaterialTheme
                            .colorScheme.primary,

                    // 非選択アイコン色
                    unselectedIconColor =
                        androidx.compose.material3.MaterialTheme
                            .colorScheme.onSurfaceVariant,

                    // 非選択テキスト色
                    unselectedTextColor =
                        androidx.compose.material3.MaterialTheme
                            .colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

/**
 * ナビゲーションバー項目データ
 */
private data class NavItem(
    val label: String,      // 表示ラベル
    val route: String,      // 遷移先ルート
    val icon: ImageVector   // アイコン
)