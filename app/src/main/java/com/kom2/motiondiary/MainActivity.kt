package com.kom2.motiondiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kom2.motiondiary.data.repository.DiaryRepository
import com.kom2.motiondiary.navigation.MotionDiaryNavGraph
import com.kom2.motiondiary.navigation.Routes
import com.kom2.motiondiary.ui.components.BottomNavBar
import com.kom2.motiondiary.ui.memories.MemoriesModal
import com.kom2.motiondiary.ui.search.SearchModal
import com.kom2.motiondiary.ui.theme.MotionDiaryThemeWithSettings
/*
 * MainActivity
 *
 * アプリのエントリーポイント（最初に起動するActivity）
 *
 * 主な役割
 * ・テーマ設定の適用
 * ・Navigation（画面遷移）の管理
 * ・BottomNavigationBarの表示
 * ・検索モーダルの表示制御
 * ・Repositoryの生成
 */

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 画面端までUIを表示できるようにする（EdgeToEdge）
        enableEdgeToEdge()

        // Applicationクラスを取得（DatabaseやDataStoreにアクセスするため）
        val app = application as MotionDiaryApplication

        setContent {

            // DataStoreから現在の言語設定を取得
            val languageCode by app.settingsDataStore.language.collectAsState(initial = "")

            /*
             * アプリ全体のテーマ設定
             * ・ダークモード
             * ・カラー設定
             * ・フォントなど
             */
            MotionDiaryThemeWithSettings(settingsDataStore = app.settingsDataStore) {

                // 画面遷移を管理するNavController
                val navController = rememberNavController()

                // 現在の画面のBackStack情報
                val backStackEntry by navController.currentBackStackEntryAsState()

                // 現在表示されている画面のRoute
                val currentRoute = backStackEntry?.destination?.route

                // 検索モーダルの表示状態
                var showSearch by remember { mutableStateOf(false) }

                // 検索モーダルの表示状態
                var showMemories by remember { mutableStateOf(false) }

                /*
                 * Repository生成
                 *
                 * Repositoryは
                 * ViewModel → Repository → DAO → Database
                 * という構造でデータアクセスを管理するためのクラス
                 */
                val diaryRepository = remember(app) {
                    DiaryRepository(
                        app.database.diaryMessageDao(),
                        app.database.dayEmotionDao(),
                        app.database.monthlyReflectionDao()
                    )
                }

                /*
                 * Scaffold
                 *
                 * Material Designの画面レイアウト
                 * ・TopBar
                 * ・BottomBar
                 * ・Content
                 * などをまとめて管理するコンポーネント
                 */
                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    // 画面下のナビゲーションバー
                    bottomBar = {
                        BottomNavBar(
                            navController = navController,
                            currentRoute = currentRoute,
                            languageCode = languageCode
                        )
                    }
                ) { innerPadding ->

                    /*
                     * 画面のメインコンテンツ
                     */
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {

                        /*
                         * アプリのNavigation Graph
                         *
                         * 各画面（Chat / Calendar / Settings など）の
                         * ルーティングを管理する
                         */
                        MotionDiaryNavGraph(
                            navController = navController,
                            app = app,
                            modifier = Modifier.fillMaxSize(),

                            // 検索ボタンが押されたとき
                            onSearchClick = { showSearch = true },
                            onMemoriesClick = { showMemories = true },
                            languageCode = languageCode
                        )

                        /*
                         * 検索モーダル
                         *
                         * showSearch が true のときだけ表示される
                         */
                        if (showSearch) {
                            SearchModal(

                                // モーダルを閉じる
                                onDismiss = { showSearch = false },

                                // 検索結果をクリックしたとき
                                onResultClick = { date ->

                                    // その日付のチャット画面へ遷移
                                    navController.navigate(Routes.chat(date))

                                    // モーダルを閉じる
                                    showSearch = false
                                },

                                // 検索に使うRepository
                                diaryRepository = diaryRepository
                            )
                        }

                        /*
                         * ふりかえりモーダル
                         *
                         * showMemories が true のときだけ表示される
                         */
                        if (showMemories) {
                            MemoriesModal(
                                // モーダルを閉じる
                                onDismiss = { showMemories = false },
                                app = app,
                                languageCode = languageCode,
                            )
                        }
                    }
                }
            }
        }
    }
}
