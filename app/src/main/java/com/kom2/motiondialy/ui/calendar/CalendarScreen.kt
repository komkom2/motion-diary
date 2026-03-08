package com.kom2.motiondialy.ui.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetScaffold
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kom2.motiondialy.MotionDialyApplication
import com.kom2.motiondialy.ui.chat.PastChatContent
import com.kom2.motiondialy.util.AppLanguage
import com.kom2.motiondialy.util.DateUtils
import com.kom2.motiondialy.util.toAppLanguage
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun monthTitleFormatterFor(language: AppLanguage): DateTimeFormatter {
    return when (language) {
        AppLanguage.EN -> DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
        AppLanguage.JA -> DateTimeFormatter.ofPattern("yyyy年M月", Locale.JAPAN)
    }
}

private fun weekDaysFor(language: AppLanguage): List<String> {
    return when (language) {
        AppLanguage.JA -> listOf("日", "月", "火", "水", "木", "金", "土")
        AppLanguage.EN -> listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onDateClick: (date: Int) -> Unit,
    onSearchClick: () -> Unit,
    app: MotionDialyApplication,
    languageCode: String,
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModelFactory(app))
) {
    val emotions by viewModel.emotions.collectAsState()
    val mainColorInt by viewModel.mainColor.collectAsState()
    val mainColor = mainColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
    val installYearMonthInt by viewModel.installYearMonth.collectAsState()
    val language = languageCode.toAppLanguage()
    val monthFormatter = remember(language) { monthTitleFormatterFor(language) }

    var showColorSheet by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableIntStateOf(0) }
    var selectedDateForColor by remember { mutableIntStateOf(0) }

    val sheetState = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()

    val pastMessages by viewModel.messagesForSelectedDate.collectAsState()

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

            val startYmInt = run {
                val base = installYearMonthInt
                    ?.let { DateUtils.yearMonthIntToYearMonth(it) }
                    ?: YearMonth.now()
                base.minusMonths(1).let { DateUtils.run { it.toInt() } }
            }
            val months =
                remember(startYmInt) { DateUtils.monthsFromInstall(startYmInt, monthsAhead = 12) }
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
                            mainColor = mainColor,
                            onDateClick = { date ->
                                selectedDate = date
                                viewModel.selectDate(date)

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
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showColorSheet = false },
            sheetState = sheetState
        ) {
            EmotionColorPickerSheet(
                currentColorInt = emotions[selectedDateForColor],
                onColorSelected = { colorInt ->
                    viewModel.saveEmotion(selectedDateForColor, colorInt)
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

@Composable
private fun MonthSection(
    yearMonth: YearMonth,
    monthFormatter: DateTimeFormatter,
    language: AppLanguage,
    emotions: Map<Int, Int>,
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
                            emotionColorInt = cell?.let { emotions[it] },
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayCell(
    dateInt: Int?,
    emotionColorInt: Int?,
    mainColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val bgColor = if (dateInt == null) {
        Color.Transparent
        //MaterialTheme.colorScheme.background
    } else {
        emotionColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.background
    }
    val dayOfMonth = dateInt?.toLocalDate()?.dayOfMonth
    val isToday = dateInt?.let { DateUtils.isToday(it) } == true

    val textColor =
        if (emotionColorInt != null) {
            Color.Black
        } else {
            MaterialTheme.colorScheme.onBackground
        }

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
            Text(
                text = dayOfMonth.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}

@Composable
private fun EmotionColorPickerSheet(
    currentColorInt: Int?,
    onColorSelected: (Int) -> Unit,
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
            items(EmotionGradientColors.size) { index ->
                val color = EmotionGradientColors[index]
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
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.5f))
                        )
                    }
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

private fun Int.toLocalDate() = com.kom2.motiondialy.util.DateUtils.run {
    this@toLocalDate.toLocalDate()
}
