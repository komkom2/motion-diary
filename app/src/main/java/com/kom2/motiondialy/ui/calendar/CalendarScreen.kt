package com.kom2.motiondialy.ui.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.kom2.motiondialy.util.DateUtils
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val monthTitleFormatter = DateTimeFormatter.ofPattern("yyyy年M月")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onDateClick: (date: Int) -> Unit,
    onSearchClick: () -> Unit,
    app: MotionDialyApplication,
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModelFactory(app))
) {
    val emotions by viewModel.emotions.collectAsState()
    val mainColorInt by viewModel.mainColor.collectAsState()
    val mainColor = mainColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primary

    var showColorSheet by remember { mutableStateOf(false) }
    var selectedDateForColor by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onSearchClick) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
            Text(
                "Calendar",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
        }

        val months = remember { DateUtils.monthsForCalendar(12, 2) }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            months.forEach { yearMonth ->
                item(key = yearMonth.toString()) {
                    MonthSection(
                        yearMonth = yearMonth,
                        emotions = emotions,
                        mainColor = mainColor,
                        onDateClick = onDateClick,
                        onDateLongClick = { date ->
                            selectedDateForColor = date
                            showColorSheet = true
                        }
                    )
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
                }
            )
        }
    }
}

@Composable
private fun MonthSection(
    yearMonth: YearMonth,
    emotions: Map<Int, Int>,
    mainColor: Color,
    onDateClick: (Int) -> Unit,
    onDateLongClick: (Int) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        Text(
            text = yearMonth.format(monthTitleFormatter),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        val cells = remember(yearMonth) { DateUtils.calendarCellsForMonth(yearMonth) }
        val rows = remember(cells) { cells.chunked(7) }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            rows.forEach { rowCells ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rowCells.forEach { cell ->
                        DayCell(
                            dateInt = cell,
                            emotionColorInt = cell?.let { emotions[it] },
                            mainColor = mainColor,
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
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    if (dateInt == null) {
        Box(Modifier.size(40.dp))
        return
    }
    val dayOfMonth = dateInt.toLocalDate()?.dayOfMonth ?: 0
    val bgColor = emotionColorInt?.let { Color(it) } ?: DefaultDayEmotionColor
    val isToday = DateUtils.isToday(dateInt)

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(bgColor)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isToday) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(mainColor)
            )
        }
        Text(
            text = dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(4.dp)
        )
    }
}

@Composable
private fun EmotionColorPickerSheet(
    currentColorInt: Int?,
    onColorSelected: (Int) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            "感情カラーを選択",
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
    }
}

private fun Int.toLocalDate() = com.kom2.motiondialy.util.DateUtils.run {
    this@toLocalDate.toLocalDate()
}
