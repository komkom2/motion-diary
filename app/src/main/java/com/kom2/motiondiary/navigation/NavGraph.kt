package com.kom2.motiondiary.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.ui.calendar.CalendarScreen
import com.kom2.motiondiary.ui.chat.ChatScreen
import com.kom2.motiondiary.ui.settings.ColorChangeScreen
import com.kom2.motiondiary.ui.settings.SettingsScreen
import com.kom2.motiondiary.util.DateUtils
/*
 * NavGraph.kt
 *
 * アプリの画面遷移（Navigation）を管理するファイル
 *
 * 主な役割
 * ・画面のルート定義
 * ・NavHostによる画面遷移管理
 * ・カレンダーから過去日記をBottomSheetで表示
 *
 * 画面構成
 * CalendarScreen   : カレンダー画面（アプリのホーム）
 * ChatScreen       : 日記チャット画面
 * SettingsScreen   : 設定画面
 * ColorChangeScreen: テーマカラー変更画面
 */


/*
 * Routes
 *
 * Navigationで使用するルート名を定義
 * 画面遷移時のURLのような役割
 */
object Routes {

    // カレンダー画面
    const val CALENDAR = "calendar"

    // チャット画面
    const val CHAT = "chat"

    // 設定画面
    const val SETTINGS = "settings"

    // カラーテーマ変更画面
    const val COLOR_CHANGE = "color_change"

    /*
     * 日付付きチャット画面のルート生成
     *
     * 例:chat/20240518
     */
    fun chat(date: Int) = "chat/$date"
}

@Composable
fun MotionDiaryNavGraph(
    navController: NavHostController = rememberNavController(),
    app: MotionDiaryApplication,
    modifier: Modifier = Modifier,
    onSearchClick: () -> Unit = {},
    onMemoriesClick: () -> Unit = {},
    languageCode: String = "ja"
) {
    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = Routes.chat(DateUtils.todayAsInt())
    ) {

        // CalendarScreen
        composable(Routes.CALENDAR) {
            CalendarScreen(
                onSearchClick = onSearchClick,
                onMemoriesClick = onMemoriesClick,
                app = app,
                languageCode = languageCode,
                navController = navController
            )
        }

        // ChatScreen
        composable(
            route = "chat/{date}",
            arguments = listOf(
                navArgument("date") { type = NavType.IntType }
            )
        ) { backStackEntry ->

            val date = backStackEntry.arguments?.getInt("date")
                ?: DateUtils.todayAsInt()

            ChatScreen(
                date = date,
                onSearchClick = onSearchClick,
                app = app,
                backStackEntry = backStackEntry,
                languageCode = languageCode
            )
        }

        // SettingsScreen
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                app = app,
                languageCode = languageCode
            )
        }

        // ColorChangeScreen
        composable(Routes.COLOR_CHANGE) {
            ColorChangeScreen(
                onNavigateBack = { navController.popBackStack() },
                app = app,
                languageCode = languageCode
            )
        }
    }
}
