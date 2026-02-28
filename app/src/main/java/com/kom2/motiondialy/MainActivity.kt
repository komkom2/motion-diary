package com.kom2.motiondialy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kom2.motiondialy.data.repository.DiaryRepository
import com.kom2.motiondialy.navigation.MotionDialyNavGraph
import com.kom2.motiondialy.navigation.Routes
import com.kom2.motiondialy.ui.components.BottomNavBar
import com.kom2.motiondialy.ui.search.SearchModal
import com.kom2.motiondialy.ui.theme.MotionDialyThemeWithSettings

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MotionDialyApplication
        setContent {
            val languageCode by app.settingsDataStore.language.collectAsState(initial = "ja")
            MotionDialyThemeWithSettings(settingsDataStore = app.settingsDataStore) {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                var showSearch by remember { mutableStateOf(false) }
                val diaryRepository = remember(app) {
                    DiaryRepository(
                        app.database.diaryMessageDao(),
                        app.database.dayEmotionDao()
                    )
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        BottomNavBar(
                            navController = navController,
                            currentRoute = currentRoute,
                            languageCode = languageCode
                        )
                    }
                ) { innerPadding ->
                    Box(Modifier.fillMaxSize().padding(innerPadding)) {
                        MotionDialyNavGraph(
                            navController = navController,
                            app = app,
                            modifier = Modifier.fillMaxSize(),
                            onSearchClick = { showSearch = true },
                            languageCode = languageCode
                        )
                        if (showSearch) {
                            SearchModal(
                                onDismiss = { showSearch = false },
                                onResultClick = { date ->
                                    navController.navigate(Routes.chat(date))
                                    showSearch = false
                                },
                                diaryRepository = diaryRepository
                            )
                        }
                    }
                }
            }
        }
    }
}
