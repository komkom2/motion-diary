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
    Color(0xFFF44336), Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFF673AB7),
    Color(0xFF3F51B5), Color(0xFF2196F3), Color(0xFF03A9F4), Color(0xFF00BCD4),
    Color(0xFF009688), Color(0xFF4CAF50), Color(0xFF8BC34A), Color(0xFFCDDC39),
    Color(0xFFFFEB3B), Color(0xFFFFC107), Color(0xFFFF9800), Color(0xFFFF5722),
    Color(0xFF795548), Color(0xFF9E9E9E), Color(0xFF607D8B)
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
