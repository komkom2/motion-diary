package com.kom2.motiondiary.ui.settings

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.util.AppLanguage
import com.kom2.motiondiary.util.toAppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    app: MotionDiaryApplication,
    languageCode: String,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(app))
) {
    val lang = languageCode.toAppLanguage()
    val currentBackground by viewModel.backgroundMode.collectAsState()
    val currentMainColor by viewModel.mainColor.collectAsState()
    val currentLanguage by viewModel.language.collectAsState()
    val currentPersona by viewModel.persona.collectAsState(initial = "")
    var showAccentDialog by remember { mutableStateOf(false) }

    val lightAccentColors = listOf(
        Color(0xFFFFCCCC),
        Color(0xFFFFCCE5),
        Color(0xFFFFCCFF),
        Color(0xFFE5CCFF),
        Color(0xFFCCCCFF),
        Color(0xFFCCE5FF),
        Color(0xFFCCFFFF),
        Color(0xFFCCFFE5),
        Color(0xFFCCFFCC),
        Color(0xFFE5FFCC),
        Color(0xFFFFFFCC),
        Color(0xFFFBD8B5),
        Color(0xFFFFE5CC)
    )

    val darkAccentColors = listOf(
        Color(0xFF626063),
        Color(0xFF4E454A),
        Color(0xFF00947A),
        Color(0xFF00AFCC),
        Color(0xFF5A4498),
        Color(0xFF007199),
        Color(0xFF004D25),
        Color(0xFF202F55),
        Color(0xFF001E43),
        Color(0xFF00885A),
        Color(0xFFDA536E),
        Color(0xFF946C45),
        Color(0xFFEA5550)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lang == AppLanguage.JA) "設定" else "Settings") },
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
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(if (lang == AppLanguage.JA) "人物設定" else "Persona")

                OutlinedTextField(
                    value = (currentPersona ?: ""),
                    onValueChange = {
                        viewModel.setPersona(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(
                            if (lang == AppLanguage.JA)
                                "例：ワンピースのサンジ"
                            else
                                "e.g. Sanji from One Piece"
                        )
                    }
                )
            }
        }
    }

    if (showAccentDialog) {
        val accentColors = if ((currentBackground ?: 0) == 0) {
            lightAccentColors   // 白背景
        } else {
            darkAccentColors    // 黒背景
        }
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
