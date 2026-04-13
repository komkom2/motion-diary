package com.kom2.motiondialy.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    app: MotionDialyApplication,
    languageCode: String,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(app))
) {
    val lang = languageCode.toAppLanguage()
    val currentBackground by viewModel.backgroundMode.collectAsState()
    val currentMainColor by viewModel.mainColor.collectAsState()
    val currentLanguage by viewModel.language.collectAsState()
    var showAccentDialog by remember { mutableStateOf(false) }

    val accentColors = listOf(
        Color(0xFFEF5350), Color(0xFFEC407A), Color(0xFFAB47BC), Color(0xFF7E57C2),
        Color(0xFF5C6BC0), Color(0xFF42A5F5), Color(0xFF29B6F6), Color(0xFF26C6DA),
        Color(0xFF26A69A), Color(0xFF66BB6A), Color(0xFF9CCC65), Color(0xFFD4E157),
        Color(0xFFFFCA28), Color(0xFFFFA726), Color(0xFFFF7043), Color(0xFF8D6E63),
        Color(0xFFB0BEC5)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lang == AppLanguage.JA) "設定" else "Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(if (lang == AppLanguage.JA) "背景色" else "Background")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = (currentBackground ?: 0) == 0,
                        onClick = { viewModel.setBackgroundMode(0) },
                        label = { Text(if (lang == AppLanguage.JA) "白" else "White") }
                    )
                    FilterChip(
                        selected = (currentBackground ?: 0) == 1,
                        onClick = { viewModel.setBackgroundMode(1) },
                        label = { Text(if (lang == AppLanguage.JA) "黒" else "Black") }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(if (lang == AppLanguage.JA) "テーマカラー" else "Theme Color")
                Button(onClick = { showAccentDialog = true }) {
                    Text(if (lang == AppLanguage.JA) "カラーを選択" else "Choose color")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(if (lang == AppLanguage.JA) "言語" else "Language")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = currentLanguage.toAppLanguage() == AppLanguage.JA,
                        onClick = { viewModel.setLanguage(AppLanguage.JA.code) },
                        label = { Text("日本語") }
                    )
                    FilterChip(
                        selected = currentLanguage.toAppLanguage() == AppLanguage.EN,
                        onClick = { viewModel.setLanguage(AppLanguage.EN.code) },
                        label = { Text("English") }
                    )
                }
            }
        }
    }

    if (showAccentDialog) {
        AlertDialog(
            onDismissRequest = { showAccentDialog = false },
            title = { Text(if (lang == AppLanguage.JA) "テーマカラー" else "Theme Color") },
            text = {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(accentColors) { color ->
                        val colorInt = color.toArgb()
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable {
                                    viewModel.setMainColor(colorInt)
                                    showAccentDialog = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (currentMainColor == colorInt) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.45f))
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAccentDialog = false }) {
                    Text(if (lang == AppLanguage.JA) "閉じる" else "Close")
                }
            },
            dismissButton = null
        )
    }
}
