package com.kom2.motiondialy.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    backgroundColor: Color? = null,
    mainColor: Color? = null,
    content: @Composable () -> Unit
) {
    val primary = mainColor ?: if (darkTheme) Purple80 else Purple40
    val colorScheme = when {
        darkTheme -> DarkColorScheme.copy(
            primary = primary,
            background = backgroundColor ?: DarkColorScheme.background,
            surface = backgroundColor ?: DarkColorScheme.surface
        )
        else -> LightColorScheme.copy(
            primary = primary,
            background = backgroundColor ?: DefaultBackgroundColor,
            surface = backgroundColor ?: LightColorScheme.surface
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MotionDialyThemeWithDataStore(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dataStore = remember { SettingsDataStore(context.applicationContext) }
    val bgInt by dataStore.backgroundColor.collectAsState(initial = null)
    val mainInt by dataStore.mainColor.collectAsState(initial = null)
    val backgroundColor = bgInt?.let { Color(it) }
    val mainColor = mainInt?.let { Color(it) }
    MotionDialyTheme(
        backgroundColor = backgroundColor,
        mainColor = mainColor,
        content = content
    )
}