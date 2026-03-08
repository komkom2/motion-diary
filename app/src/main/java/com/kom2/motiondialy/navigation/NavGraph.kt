package com.kom2.motiondialy.navigation

import androidx.compose.foundation.layout.Box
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

object Routes {
    const val CALENDAR = "calendar"
    const val CHAT = "chat"
    const val SETTINGS = "settings"
    const val COLOR_CHANGE = "color_change"

    fun chat(date: Int) = "chat/$date"
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MotionDialyNavGraph(
    navController: NavHostController = rememberNavController(),
    app: MotionDialyApplication,
    modifier: Modifier = Modifier,
    onSearchClick: () -> Unit = {},
    languageCode: String = "ja"
) {
    var selectedDate by remember { mutableStateOf<Int?>(null) }
    val scaffoldState = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()

    val viewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModelFactory(app)
    )
    val pastMessages by viewModel.messagesForSelectedDate.collectAsState()

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 0.dp,
        sheetContent = {
            if (selectedDate != null) {
                PastChatContent(
                    date = selectedDate!!,
                    messages = pastMessages,
                    app = app,
                    languageCode = languageCode
                )
            } else {
                Spacer(modifier = Modifier.height(1.dp))
            }
        },
    ) {
        NavHost(
        navController = navController,
        startDestination = Routes.CALENDAR
    ) {
        composable(Routes.CALENDAR) {
            CalendarScreen(
                onDateClick = { date ->
                    if (date == DateUtils.todayAsInt()) {
                        navController.navigate(Routes.chat(date))
                    } else {
                        selectedDate = date
                        viewModel.selectDate(date)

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
        composable(
            route = "chat/{date}",
            arguments = listOf(navArgument("date") { type = NavType.IntType })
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

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onColorChangeClick = { navController.navigate(Routes.COLOR_CHANGE) },
                onNavigateBack = { navController.popBackStack() },
                app = app,
                languageCode = languageCode
            )
        }
        composable(Routes.COLOR_CHANGE) {
            ColorChangeScreen(
                onNavigateBack = { navController.popBackStack() },
                app = app,
                languageCode = languageCode
            )
        }
    }
    }
}
