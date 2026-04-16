package com.kom2.motiondiary.ui.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondiary.MotionDiaryApplication
import com.kom2.motiondiary.ui.chat.PastChatContent
import com.kom2.motiondiary.util.AppLanguage
import com.kom2.motiondiary.util.DateUtils
import com.kom2.motiondiary.util.toAppLanguage
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
/*
 * CalendarScreen.kt
 *
 * アプリのホーム画面となるカレンダー画面
 *
 * 主な機能
 * ・月ごとのカレンダー表示
 * ・日付タップ → その日の日記を表示
 * ・日付長押し → 気分（猫画像）設定
 * ・今日の日付を枠で強調
 * ・日本語 / 英語 表示切替
 */

/*
 * 月タイトルのフォーマットを言語ごとに変更する
 *
 * 日本語: 2025年3月
 * 英語  : March 2025
 */
private fun monthTitleFormatterFor(language: AppLanguage): DateTimeFormatter {
    return when (language) {
        AppLanguage.EN -> DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
        AppLanguage.JA -> DateTimeFormatter.ofPattern("yyyy年M月", Locale.JAPAN)
    }
}

/*
 * 曜日表示を言語ごとに切り替える
 *
 * 日本語: 日 月 火 水 木 金 土
 * 英語  : Sun Mon Tue Wed Thu Fri Sat
 */
private fun weekDaysFor(language: AppLanguage): List<String> {
    return when (language) {
        AppLanguage.JA -> listOf("日", "月", "火", "水", "木", "金", "土")
        AppLanguage.EN -> listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    }
}

/*
 * CalendarScreen
 *
 * カレンダー画面のメインUI
 *
 * onDateClick   : 日付タップ時
 * onSearchClick : 検索ボタン
 * app           : Application (DB / DataStoreアクセス)
 * languageCode  : 言語設定
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onSearchClick: () -> Unit,
    app: MotionDiaryApplication,
    languageCode: String,
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModelFactory(app))
) {
// 日付ごとの気分インデックス（0..4）
    val emotions by viewModel.emotions.collectAsState()

// アプリのメインカラー
    val mainColorInt by viewModel.mainColor.collectAsState()

// Int → Color
    val mainColor = mainColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primary

// アプリインストール月
    val installYearMonthInt by viewModel.installYearMonth.collectAsState()

// 言語設定
    val language = languageCode.toAppLanguage()

// 月タイトルフォーマッター
    val monthFormatter = remember(language) { monthTitleFormatterFor(language) }

// 気分画像選択シート
    var showColorSheet by remember { mutableStateOf(false) }

// カレンダーで選択された日付
    var selectedDate by remember { mutableIntStateOf(0) }

// 気分変更対象の日付
    var selectedDateForColor by remember { mutableIntStateOf(0) }

    val sheetState = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()

    val pastMessages by viewModel.messagesForSelectedDate.collectAsState()
    val datesWithMessages by viewModel.datesWithMessages.collectAsState()
    val monthlyReflectionCard by viewModel.monthlyReflectionCard.collectAsState()

    /*
     * カレンダー下から表示される
     * 過去日記BottomSheet
     */
    BottomSheetScaffold(
        scaffoldState = sheetState,
        sheetPeekHeight = 0.dp,
        sheetContent = {
            PastChatContent(
                date = selectedDate,
                messages = pastMessages,
                app = app,
                languageCode = languageCode
            )
        }
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
                Text(
                    if (language == AppLanguage.JA) "カレンダー" else "Calendar",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
            }

            monthlyReflectionCard?.let { card ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = card.comment,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            val startYmInt = run {
                val base = installYearMonthInt
                    ?.let { DateUtils.yearMonthIntToYearMonth(it) }
                    ?: YearMonth.now()
                base.minusMonths(1).let { DateUtils.run { it.toInt() } }
            }
            val months =
                remember(startYmInt) { DateUtils.monthsFromInstall(startYmInt, monthsAhead = 12) }
            /** カレンダー月リスト LazyColumnで複数月を表示 */
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                months.forEach { yearMonth ->
                    item(key = yearMonth.toString()) {
                        MonthSection(
                            yearMonth = yearMonth,
                            monthFormatter = monthFormatter,
                            language = language,
                            emotions = emotions,
                            datesWithMessages = datesWithMessages,
                            mainColor = mainColor,
                            onDateClick = { date ->

                                // 選択日付
                                selectedDate = date

                                // ViewModelに通知
                                viewModel.selectDate(date)

                                // BottomSheet表示
                                scope.launch {
                                    sheetState.bottomSheetState.expand()
                                }
                            },
                            onDateLongClick = { date ->
                                selectedDateForColor = date
                                showColorSheet = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showColorSheet) {
        val modalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showColorSheet = false },
            sheetState = modalSheetState
        ) {
            EmotionImagePickerSheet(
                currentEmotionIndex = emotions[selectedDateForColor],
                onEmotionSelected = { index ->
                    viewModel.saveEmotion(selectedDateForColor, index)
                    showColorSheet = false
                },
                onClear = {
                    viewModel.clearEmotion(selectedDateForColor)
                    showColorSheet = false
                }
            )
        }
    }
}

/*
 * MonthSection
 *
 * 1ヶ月分のカレンダーUI
 *
 * yearMonth       : 表示する年月
 * emotions        : 日付ごとの気分インデックス
 * mainColor       : 今日の枠カラー
 */
@Composable
private fun MonthSection(
    yearMonth: YearMonth,
    monthFormatter: DateTimeFormatter,
    language: AppLanguage,
    emotions: Map<Int, Int>,
    datesWithMessages: Set<Int>,
    mainColor: Color,
    onDateClick: (Int) -> Unit,
    onDateLongClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(8.dp)
    ) {
        Text(
            text = yearMonth.atDay(1).format(monthFormatter),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 5.dp, bottom = 8.dp),
        )
        val cells = remember(yearMonth) { DateUtils.calendarCellsForMonth(yearMonth) }
        val rows = remember(cells) {
            cells.chunked(7).map { row ->
                if (row.size == 7) row else row + List(7 - row.size) { null }
            }
        }

        val weekDays = remember(language) { weekDaysFor(language) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            weekDays.forEach { day ->
                Box(
                    modifier = Modifier
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            rows.forEach { rowCells ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    rowCells.forEach { cell ->
                        DayCell(
                            dateInt = cell,
                            emotionIndex = cell?.let { emotions[it] },
                            hasChatHistory = cell?.let { it in datesWithMessages } == true,
                            mainColor = mainColor,
                            modifier = Modifier.weight(1f),
                            onClick = { cell?.let { onDateClick(it) } },
                            onLongClick = { cell?.let { onDateLongClick(it) } }
                        )
                    }
                }
            }
        }
    }
}

/*
 * DayCell
 *
 * カレンダーの1日分のセル
 *
 * dateInt          : 日付
 * emotionIndex     : 気分画像インデックス（0..4）、未設定は null
 * mainColor        : 今日枠カラー
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayCell(
    dateInt: Int?,
    emotionIndex: Int?,
    hasChatHistory: Boolean,
    mainColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val bgColor = if (dateInt == null) {
        Color.Transparent
    } else {
        MaterialTheme.colorScheme.background
    }
    val dayOfMonth = dateInt?.toLocalDate()?.dayOfMonth
    val isToday = dateInt?.let { DateUtils.isToday(it) } == true

    val textColor = MaterialTheme.colorScheme.onBackground

    Box(
        modifier = modifier
            .fillMaxHeight()
            .then(
                if (isToday) {
                    Modifier.border(
                        width = 1.dp,
                        color = mainColor,
                        shape = RoundedCornerShape(5.dp)
                    )
                } else Modifier
            )
            .background(bgColor)
            .then(
                if (dateInt != null) {
                    Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                } else Modifier
            )
            .padding(4.dp)
    ) {
        if (dayOfMonth != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor
                )
                if (hasChatHistory) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Has chat history",
                        tint = textColor,
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .size(12.dp)
                    )
                }
            }
            emotionIndex?.let { idx ->
                if (idx in NekoEmotionImages.orderedResIds.indices) {
                    Image(
                        painter = painterResource(NekoEmotionImages.orderedResIds[idx]),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp)
                            .size(28.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}

/*
 * EmotionImagePickerSheet
 *
 * 日付長押し時に表示される気分画像選択シート
 * 並び: sad, angry, normal, content, happy
 */
@Composable
private fun EmotionImagePickerSheet(
    currentEmotionIndex: Int?,
    onEmotionSelected: (Int) -> Unit,
    onClear: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            "今日の気分を選択してください",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            state = rememberLazyListState()
        ) {
            items(NekoEmotionImages.count) { index ->
                val resId = NekoEmotionImages.orderedResIds[index]
                val selected = currentEmotionIndex == index
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onEmotionSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(resId),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
        Text(
            text = "リセット",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(top = 24.dp)
                .align(Alignment.CenterHorizontally)
                .clickable { onClear() }
        )
    }
}

/*
 * Int日付 → LocalDate変換
 *
 * 例
 * 20250308 → LocalDate
 */
private fun Int.toLocalDate() = com.kom2.motiondiary.util.DateUtils.run {
    this@toLocalDate.toLocalDate()
}
