package com.arshiaexplains.planti.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.ui.components.PlantiEmptyStateCard
import com.arshiaexplains.planti.ui.components.SectionSurfaceCard
import com.arshiaexplains.planti.ui.components.TaskListCard
import com.arshiaexplains.planti.ui.theme.PlantiTheme
import com.arshiaexplains.planti.ui.theme.SemanticSuccess
import com.arshiaexplains.planti.ui.viewmodel.PlantiUiState

enum class CalendarViewMode {
    MONTHLY,
    DAILY
}

@Composable
fun CalendarScreen(
    state: PlantiUiState,
    onAddTaskForDate: (Long) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleComplete: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val isPersian = state.settings.language.isPersian
    var viewMode by remember { mutableStateOf(CalendarViewMode.MONTHLY) }
    var selectedEpochDay by remember { mutableLongStateOf(state.todayEpochDay) }

    val initialYm = remember(selectedEpochDay, isPersian) {
        PlantiCalendarEngine.yearMonthOf(selectedEpochDay, isPersian)
    }
    var displayYear by remember { mutableIntStateOf(initialYm.first) }
    var displayMonth by remember { mutableIntStateOf(initialYm.second) }

    // Synchronize displayed month/year cleanly when language switches between Jalali and Gregorian
    LaunchedEffect(isPersian) {
        val (y, m) = PlantiCalendarEngine.yearMonthOf(selectedEpochDay, isPersian)
        displayYear = y
        displayMonth = m
    }

    val tasksByDay = remember(state.allTasks) {
        state.allTasks.groupBy { it.dueEpochDay }
    }
    val categoryMap = remember(state.categories) {
        state.categories.associateBy { it.id }
    }
    val selectedDayTasks = remember(tasksByDay, selectedEpochDay) {
        tasksByDay[selectedEpochDay].orEmpty().sortedWith(
            compareBy<TaskEntity>(
                { it.isCompleted },
                { it.startTimeMinutes ?: Int.MAX_VALUE },
                { -it.priority.weight }
            )
        )
    }
    var pendingDeleteTask by remember { mutableStateOf<TaskEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("calendar_screen"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Mode Toggle + Jump Today
        item(key = "calendar_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.calendar_title),
                    style = MaterialTheme.typography.headlineLarge
                )
                TextButton(
                    onClick = {
                        selectedEpochDay = state.todayEpochDay
                        val (y, m) = PlantiCalendarEngine.yearMonthOf(state.todayEpochDay, isPersian)
                        displayYear = y
                        displayMonth = m
                    },
                    modifier = Modifier.testTag("calendar_today_button")
                ) {
                    Text(stringResource(R.string.action_today))
                }
            }
        }

        item(key = "calendar_mode_toggle") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = viewMode == CalendarViewMode.MONTHLY,
                    onClick = { viewMode = CalendarViewMode.MONTHLY },
                    label = { Text(stringResource(R.string.calendar_mode_monthly)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calendar_mode_monthly")
                )
                FilterChip(
                    selected = viewMode == CalendarViewMode.DAILY,
                    onClick = { viewMode = CalendarViewMode.DAILY },
                    label = { Text(stringResource(R.string.calendar_mode_daily)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calendar_mode_daily")
                )
            }
        }

        // Calendar Card (Monthly Grid or Daily Strip)
        item(key = "calendar_body") {
            SectionSurfaceCard {
                AnimatedContent(targetState = viewMode, label = "calendarModeAnim") { mode ->
                    if (mode == CalendarViewMode.MONTHLY) {
                        MonthlyCalendarGrid(
                            year = displayYear,
                            month = displayMonth,
                            selectedEpochDay = selectedEpochDay,
                            todayEpochDay = state.todayEpochDay,
                            isPersian = isPersian,
                            tasksByDay = tasksByDay,
                            onPrevMonth = {
                                val (ny, nm) = PlantiCalendarEngine.shiftMonth(displayYear, displayMonth, -1)
                                displayYear = ny
                                displayMonth = nm
                            },
                            onNextMonth = {
                                val (ny, nm) = PlantiCalendarEngine.shiftMonth(displayYear, displayMonth, 1)
                                displayYear = ny
                                displayMonth = nm
                            },
                            onSelectDay = { day ->
                                selectedEpochDay = day
                            }
                        )
                    } else {
                        DailyCalendarNavigator(
                            selectedEpochDay = selectedEpochDay,
                            todayEpochDay = state.todayEpochDay,
                            isPersian = isPersian,
                            tasksByDay = tasksByDay,
                            onSelectDay = { day ->
                                selectedEpochDay = day
                                val (y, m) = PlantiCalendarEngine.yearMonthOf(day, isPersian)
                                displayYear = y
                                displayMonth = m
                            }
                        )
                    }
                }
            }
        }

        // Selected Date Tasks Header
        item(key = "selected_day_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.calendar_tasks_on_date),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = PlantiCalendarEngine.formatFullDate(selectedEpochDay, isPersian),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                FilledTonalButton(
                    onClick = { onAddTaskForDate(selectedEpochDay) },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add_task), style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (selectedDayTasks.isEmpty()) {
            item(key = "empty_calendar_day") {
                PlantiEmptyStateCard(
                    icon = Icons.Rounded.EventAvailable,
                    title = PlantiCalendarEngine.formatShortDate(selectedEpochDay, isPersian),
                    description = stringResource(R.string.calendar_empty_day),
                    actionLabel = stringResource(R.string.calendar_add_for_day),
                    onAction = { onAddTaskForDate(selectedEpochDay) }
                )
            }
        } else {
            items(selectedDayTasks, key = { it.id }) { task ->
                TaskListCard(
                    task = task,
                    category = categoryMap[task.categoryId],
                    isPersian = isPersian,
                    todayEpochDay = state.todayEpochDay,
                    onToggleComplete = { onToggleComplete(task.id) },
                    onClick = { onEditTask(task) },
                    onDeleteRequest = { pendingDeleteTask = task }
                )
            }
        }
    }

    pendingDeleteTask?.let { taskToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTask = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text(stringResource(R.string.editor_delete_confirm_title)) },
            text = { Text(stringResource(R.string.editor_delete_confirm_body, taskToDelete.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTask(taskToDelete.id)
                        pendingDeleteTask = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTask = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun MonthlyCalendarGrid(
    year: Int,
    month: Int,
    selectedEpochDay: Long,
    todayEpochDay: Long,
    isPersian: Boolean,
    tasksByDay: Map<Long, List<TaskEntity>>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (Long) -> Unit
) {
    val cells = remember(year, month, isPersian) {
        PlantiCalendarEngine.buildMonthGrid(year, month, isPersian)
    }
    val headers = remember(isPersian) { PlantiCalendarEngine.weekdayHeaders(isPersian) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.calendar_prev_month)
                )
            }
            Text(
                text = PlantiCalendarEngine.formatMonthYear(year, month, isPersian),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onNextMonth) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.calendar_next_month)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            headers.forEach { dayHeader ->
                Text(
                    text = dayHeader,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { dayEpoch ->
                    val dayTasks = if (dayEpoch != null) tasksByDay[dayEpoch].orEmpty() else emptyList()
                    val hasPending = dayTasks.any { !it.isCompleted }
                    val hasCompleted = dayTasks.any { it.isCompleted }
                    val isSelected = dayEpoch == selectedEpochDay
                    val isToday = dayEpoch == todayEpochDay

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.95f)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    dayEpoch == null -> Color.Transparent
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    else -> Color.Transparent
                                }
                            )
                            .clickable(enabled = dayEpoch != null) {
                                if (dayEpoch != null) onSelectDay(dayEpoch)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayEpoch != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                val dayNum = PlantiCalendarEngine.dayNumberInLocale(dayEpoch, isPersian)
                                Text(
                                    text = PlantiCalendarEngine.formatNumber(dayNum, isPersian),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        isToday -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (dayTasks.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (hasPending) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                                                    )
                                            )
                                        }
                                        if (hasCompleted) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) Color.White.copy(alpha = 0.8f) else SemanticSuccess
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyCalendarNavigator(
    selectedEpochDay: Long,
    todayEpochDay: Long,
    isPersian: Boolean,
    tasksByDay: Map<Long, List<TaskEntity>>,
    onSelectDay: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onSelectDay(selectedEpochDay - 1L) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.calendar_prev_day)
                )
            }
            Text(
                text = PlantiCalendarEngine.formatFullDate(selectedEpochDay, isPersian),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onSelectDay(selectedEpochDay + 1L) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.calendar_next_day)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (-3L..3L).forEach { offset ->
                val day = selectedEpochDay + offset
                val isSelected = day == selectedEpochDay
                val isToday = day == todayEpochDay
                val count = tasksByDay[day]?.size ?: 0
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectDay(day) },
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = if (isToday && !isSelected) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    } else null
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = PlantiCalendarEngine.formatWeekdayShort(day, isPersian),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val dayNum = PlantiCalendarEngine.dayNumberInLocale(day, isPersian)
                        Text(
                            text = PlantiCalendarEngine.formatNumber(dayNum, isPersian),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        count == 0 -> Color.Transparent
                                        isSelected -> Color.White
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarScreenPreview() {
    PlantiTheme(themeMode = AppThemeMode.LIGHT, language = AppLanguage.PERSIAN) {
        CalendarScreen(
            state = PlantiUiState(
                isLoading = false,
                categories = CategoryEntity.builtInDefaults()
            ),
            onAddTaskForDate = {},
            onEditTask = {},
            onToggleComplete = {},
            onDeleteTask = {}
        )
    }
}
