package com.kom2.motiondialy.navigation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.ui.calendar.CalendarScreen
import com.kom2.motiondialy.ui.chat.ChatScreen
import com.kom2.motiondialy.ui.settings.ColorChangeScreen
import com.kom2.motiondialy.ui.settings.SettingsScreen
import com.kom2.motiondialy.util.DateUtils

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondialy.ui.calendar.CalendarViewModel
import com.kom2.motiondialy.ui.calendar.CalendarViewModelFactory
import com.kom2.motiondialy.ui.chat.PastChatContent
import kotlinx.coroutines.launch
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
     * 例:
     * chat/20240518
     */
    fun chat(date: Int) = "chat/$date"
}




@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MotionDialyNavGraph(

    // 画面遷移を管理するコントローラー
    navController: NavHostController = rememberNavController(),

    // Applicationクラス（DBやDataStoreアクセス用）
    app: MotionDialyApplication,

    modifier: Modifier = Modifier,

    // 検索ボタン押下イベント
    onSearchClick: () -> Unit = {},

    // 言語設定
    languageCode: String = "ja"
) {

    /*
     * カレンダーで選択された日付
     * null の場合はボトムシート非表示
     */
    var selectedDate by remember { mutableStateOf<Int?>(null) }

    // BottomSheetの状態管理
    val scaffoldState = rememberBottomSheetScaffoldState()

    // CoroutineScope（BottomSheet操作用）
    val scope = rememberCoroutineScope()




    /*
     * カレンダー用ViewModel
     * 選択された日付の日記を取得する
     */
    val viewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModelFactory(app)
    )

    /*
     * 選択された日付のメッセージ一覧
     */
    val pastMessages by viewModel.messagesForSelectedDate.collectAsState()




    /*
     * BottomSheetScaffold
     *
     * カレンダー画面の下から
     * 「過去日記」を表示するためのボトムシート
     */
    BottomSheetScaffold(

        scaffoldState = scaffoldState,

        // 最初はボトムシートを非表示
        sheetPeekHeight = 0.dp,

        sheetContent = {

            // 日付が選択されている場合のみ表示
            if (selectedDate != null) {

                /*
                 * 過去日記表示UI
                 */
                PastChatContent(
                    date = selectedDate!!,
                    messages = pastMessages,
                    app = app,
                    languageCode = languageCode
                )

            } else {

                // 空コンテンツ
                Spacer(modifier = Modifier.height(1.dp))
            }
        },
    ) {




        /*
         * NavHost
         *
         * アプリ内の画面遷移を定義する場所
         */
        NavHost(
            navController = navController,

            // アプリ起動時の最初の画面
            startDestination = Routes.CALENDAR
        ) {




            /*
             * CalendarScreen
             *
             * カレンダー画面
             */
            composable(Routes.CALENDAR) {

                CalendarScreen(

                    /*
                     * 日付がタップされたとき
                     */
                    onDateClick = { date ->

                        // 今日の日付ならチャット画面へ
                        if (date == DateUtils.todayAsInt()) {

                            navController.navigate(Routes.chat(date))

                        } else {

                            // 過去日付ならボトムシート表示
                            selectedDate = date

                            // ViewModelに選択日付を通知
                            viewModel.selectDate(date)

                            // BottomSheetを展開
                            scope.launch {
                                scaffoldState.bottomSheetState.expand()
                            }
                        }
                    },

                    onSearchClick = onSearchClick,

                    app = app,

                    languageCode = languageCode
                )
            }




            /*
             * ChatScreen
             *
             * 日記を書くチャット画面
             */
            composable(
                route = "chat/{date}",

                arguments = listOf(
                    navArgument("date") { type = NavType.IntType }
                )
            ) { backStackEntry ->

                // Navigation引数から日付取得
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




            /*
             * SettingsScreen
             *
             * アプリ設定画面
             */
            composable(Routes.SETTINGS) {

                SettingsScreen(

                    // カラー変更画面へ遷移
                    onColorChangeClick = {
                        navController.navigate(Routes.COLOR_CHANGE)
                    },

                    // 戻る
                    onNavigateBack = {
                        navController.popBackStack()
                    },

                    app = app,

                    languageCode = languageCode
                )
            }




            /*
             * ColorChangeScreen
             *
             * テーマカラー変更画面
             */
            composable(Routes.COLOR_CHANGE) {

                ColorChangeScreen(

                    // 戻る
                    onNavigateBack = {
                        navController.popBackStack()
                    },

                    app = app,

                    languageCode = languageCode
                )
            }
        }
    }
}
