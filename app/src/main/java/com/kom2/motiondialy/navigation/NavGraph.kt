package com.kom2.motiondialy.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kom2.motiondialy.ui.calendar.CalendarScreen
import com.kom2.motiondialy.ui.chat.ChatScreen
import com.kom2.motiondialy.ui.settings.ColorChangeScreen
import com.kom2.motiondialy.ui.settings.SettingsScreen

object Routes {
    const val CALENDAR = "calendar"
    const val CHAT = "chat"
    const val SETTINGS = "settings"
    const val COLOR_CHANGE = "color_change"

    fun chat(date: Int) = "chat/$date"
}

@Composable
fun MotionDialyNavGraph(
    navController: NavHostController = rememberNavController(),
    app: com.kom2.motiondialy.MotionDialyApplication,
    modifier: Modifier = Modifier,
    onSearchClick: () -> Unit = {}
) {
    Box(modifier) {
        NavHost(
        navController = navController,
        startDestination = Routes.CALENDAR
    ) {
        composable(Routes.CALENDAR) {
            CalendarScreen(
                onDateClick = { date -> navController.navigate(Routes.chat(date)) },
                onSearchClick = onSearchClick,
                app = app
            )
        }
        composable(
            route = "chat/{date}",
            arguments = listOf(navArgument("date") { type = NavType.IntType })
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.getInt("date")
                ?: com.kom2.motiondialy.util.DateUtils.todayAsInt()
            ChatScreen(
                date = date,
                onNavigateBack = { navController.popBackStack() },
                onSearchClick = onSearchClick,
                app = app,
                backStackEntry = backStackEntry
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onColorChangeClick = { navController.navigate(Routes.COLOR_CHANGE) },
                onNavigateBack = { navController.popBackStack() },
                app = app
            )
        }
        composable(Routes.COLOR_CHANGE) {
            ColorChangeScreen(
                onNavigateBack = { navController.popBackStack() },
                app = app
            )
        }
    }
    }
}
