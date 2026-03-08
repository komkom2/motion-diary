package com.kom2.motiondialy.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.util.AppLanguage
import com.kom2.motiondialy.util.toAppLanguage

/** Simple color picker colors (HSV-based: hue sweep + a few sat/val) */
private val PickerColors = listOf(
    Color(0xFFEF5350), // soft red
    Color(0xFFEC407A), // pink
    Color(0xFFAB47BC), // purple
    Color(0xFF7E57C2), // deep purple
    Color(0xFF5C6BC0), // indigo
    Color(0xFF42A5F5), // blue
    Color(0xFF29B6F6), // light blue
    Color(0xFF26C6DA), // cyan
    Color(0xFF26A69A), // teal
    Color(0xFF66BB6A), // green
    Color(0xFF9CCC65), // light green
    Color(0xFFD4E157), // lime
    Color(0xFFFFCA28), // amber
    Color(0xFFFFA726), // orange
    Color(0xFFFF7043), // deep orange
    Color(0xFF8D6E63), // brown
    Color(0xFFB0BEC5)  // blue grey
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorChangeScreen(
    onNavigateBack: () -> Unit,
    app: MotionDialyApplication,
    languageCode: String,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(app))
) {
    val currentMain by viewModel.mainColor.collectAsState()
    val bgMode by viewModel.backgroundMode.collectAsState()
    val lang = languageCode.toAppLanguage()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lang == AppLanguage.JA) "カラー変更" else "Colors") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                if (lang == AppLanguage.JA) "背景" else "Background",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            BackgroundModeToggle(
                selectedMode = bgMode ?: 0,
                onSelect = { viewModel.setBackgroundMode(it) },
                language = lang
            )

            Text(
                if (lang == AppLanguage.JA) "メイン色" else "Accent",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )
            ColorPickerRow(
                currentColorInt = currentMain,
                onColorSelected = { viewModel.setMainColor(it) }
            )
        }
    }
}

@Composable
private fun BackgroundModeToggle(
    selectedMode: Int,
    onSelect: (Int) -> Unit,
    language: AppLanguage
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilterChip(
            selected = selectedMode == 0,
            onClick = { onSelect(0) },
            label = { Text(if (language == AppLanguage.JA) "白" else "White") }
        )
        FilterChip(
            selected = selectedMode == 1,
            onClick = { onSelect(1) },
            label = { Text(if (language == AppLanguage.JA) "黒" else "Black") }
        )
    }
}

@Composable
private fun ColorPickerRow(
    currentColorInt: Int?,
    onColorSelected: (Int) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(PickerColors) { _, color ->
            val colorInt = color.toArgb()
            val selected = currentColorInt == colorInt
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color)
                    .clickable { onColorSelected(colorInt) },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}
