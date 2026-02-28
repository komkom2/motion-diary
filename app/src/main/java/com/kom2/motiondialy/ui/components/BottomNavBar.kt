package com.kom2.motiondialy.ui.components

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
import com.kom2.motiondialy.navigation.Routes
import com.kom2.motiondialy.util.toAppLanguage
import com.kom2.motiondialy.util.DateUtils

@Composable
fun BottomNavBar(
    navController: NavController,
    currentRoute: String?,
    languageCode: String
) {
    val lang = languageCode.toAppLanguage()
    val items = listOf(
        NavItem(
            label = if (lang == com.kom2.motiondialy.util.AppLanguage.JA) "カレンダー" else "Calendar",
            route = Routes.CALENDAR,
            icon = Icons.Default.CalendarMonth
        ),
        NavItem(
            label = if (lang == com.kom2.motiondialy.util.AppLanguage.JA) "チャット" else "Chat",
            route = Routes.chat(DateUtils.todayAsInt()),
            icon = Icons.Default.Chat
        ),
        NavItem(
            label = if (lang == com.kom2.motiondialy.util.AppLanguage.JA) "設定" else "Settings",
            route = Routes.SETTINGS,
            icon = Icons.Default.Settings
        )
    )
    val isSelected: (String) -> Boolean = { route ->
        when {
            currentRoute == route -> true
            route == Routes.CALENDAR -> currentRoute == Routes.CALENDAR
            route.startsWith("chat") -> currentRoute?.startsWith("chat") == true
            route == Routes.SETTINGS -> currentRoute == Routes.SETTINGS || currentRoute == Routes.COLOR_CHANGE
            else -> false
        }
    }

    NavigationBar {
        items.forEach { item ->
            val selected = isSelected(item.route)
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(item.route) {
                            popUpTo(Routes.CALENDAR) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

private data class NavItem(val label: String, val route: String, val icon: ImageVector)
