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

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun MotionDialyTheme(
    darkTheme: Boolean,
    mainColor: Color? = null,
    content: @Composable () -> Unit
) {
    val primary = mainColor ?: if (darkTheme) Purple80 else Purple40
    val backgroundColor = if (darkTheme) Color.Black else Color.White
    AppThemeState.isDark = darkTheme
    val colorScheme = when {
        darkTheme -> DarkColorScheme.copy(
            primary = primary,
            background = backgroundColor,
            surface = backgroundColor
        )
        else -> LightColorScheme.copy(
            primary = primary,
            background = backgroundColor,
            surface = backgroundColor
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MotionDialyThemeWithSettings(
    settingsDataStore: SettingsDataStore,
    content: @Composable () -> Unit
) {
    val bgMode by settingsDataStore.backgroundMode.collectAsState(initial = null)
    val mainInt by settingsDataStore.mainColor.collectAsState(initial = null)
    val mainColor = mainInt?.let { Color(it) }
    val darkTheme = (bgMode ?: 0) == 1
    MotionDialyTheme(
        darkTheme = darkTheme,
        mainColor = mainColor,
        content = content
    )
}

object AppThemeState {
    var isDark by mutableStateOf(false)
}