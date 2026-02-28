package com.kom2.motiondialy.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.util.AppLanguage
import com.kom2.motiondialy.util.toAppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onColorChangeClick: () -> Unit,
    onNavigateBack: () -> Unit,
    app: MotionDialyApplication,
    languageCode: String,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModelFactory(app))
) {
    val lang = languageCode.toAppLanguage()
    val currentLanguage by viewModel.language.collectAsState()
    var showLanguageDialog by remember { mutableStateOf(false) }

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
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ListItem(
                headlineContent = { Text(if (lang == AppLanguage.JA) "カラー変更" else "Color") },
                leadingContent = {
                    Icon(Icons.Default.Palette, contentDescription = null)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onColorChangeClick)
            )
            ListItem(
                headlineContent = { Text(if (lang == AppLanguage.JA) "言語切り替え" else "Language") },
                supportingContent = {
                    val current = currentLanguage.toAppLanguage()
                    Text(if (current == AppLanguage.JA) "日本語" else "English")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLanguageDialog = true }
            )
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(if (lang == AppLanguage.JA) "言語" else "Language") },
            text = {
                Column {
                    ListItem(
                        headlineContent = { Text("日本語") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setLanguage(AppLanguage.JA.code)
                                showLanguageDialog = false
                            }
                    )
                    ListItem(
                        headlineContent = { Text("English") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setLanguage(AppLanguage.EN.code)
                                showLanguageDialog = false
                            }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(if (lang == AppLanguage.JA) "閉じる" else "Close")
                }
            },
            dismissButton = null
        )
    }
}
