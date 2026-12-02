package com.arshiaexplains.planti.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.RecurrenceType
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.ui.theme.SemanticDanger
import com.arshiaexplains.planti.ui.theme.parseHexColorOrDefault

@Composable
fun SectionSurfaceCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun PlantiEmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskListCard(
    task: TaskEntity,
    category: CategoryEntity?,
    isPersian: Boolean,
    todayEpochDay: Long,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onDeleteRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accentColor = parseHexColorOrDefault(
        task.customColorHex ?: category?.colorHex,
        MaterialTheme.colorScheme.primary
    )
    val isOverdue = !task.isCompleted && task.dueEpochDay < todayEpochDay
    val checkBg by animateColorAsState(
        targetValue = if (task.isCompleted) accentColor else Color.Transparent,
        label = "taskCheckBg"
    )
    val cardBg = if (task.isCompleted) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}")
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (isOverdue) {
                SemanticDanger.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Color accent pill strip
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .width(4.dp)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = if (task.isCompleted) 0.4f else 1f))
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Accessible 48dp completion toggle button
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("task_toggle_${task.id}")
                    .clip(CircleShape)
                    .clickable(onClick = onToggleComplete),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(checkBg)
                        .border(
                            width = 2.dp,
                            color = if (task.isCompleted) accentColor else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = stringResource(R.string.cd_toggle_complete),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Due date badge
                    MetaPill(
                        icon = Icons.Rounded.CalendarToday,
                        label = PlantiCalendarEngine.formatShortDate(task.dueEpochDay, isPersian),
                        tint = if (isOverdue) SemanticDanger else MaterialTheme.colorScheme.onSurfaceVariant,
                        containerColor = if (isOverdue) {
                            SemanticDanger.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        }
                    )

                    // Start time badge
                    task.startTimeMinutes?.let { startMin ->
                        MetaPill(
                            icon = Icons.Rounded.Schedule,
                            label = PlantiCalendarEngine.formatTime(startMin, isPersian),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        )
                    }

                    // Reminder badge
                    if (task.reminderEnabled && task.reminderTimeMinutes != null) {
                        MetaPill(
                            icon = Icons.Rounded.Alarm,
                            label = PlantiCalendarEngine.formatTime(task.reminderTimeMinutes, isPersian),
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        )
                    }

                    // Priority badge
                    val pColor = task.priority.semanticColor()
                    val pLabel = when (task.priority) {
                        TaskPriority.LOW -> stringResource(R.string.priority_low)
                        TaskPriority.MEDIUM -> stringResource(R.string.priority_medium)
                        TaskPriority.HIGH -> stringResource(R.string.priority_high)
                    }
                    MetaPill(
                        icon = null,
                        label = pLabel,
                        tint = pColor,
                        containerColor = pColor.copy(alpha = 0.14f)
                    )

                    // Category badge
                    if (category != null) {
                        val catColor = parseHexColorOrDefault(category.colorHex)
                        MetaPill(
                            icon = CategoryIconCatalog.iconFor(category.iconKey),
                            label = category.resolveDisplayName(context),
                            tint = catColor,
                            containerColor = catColor.copy(alpha = 0.13f)
                        )
                    }

                    // Recurrence badge
                    if (task.recurrenceType != RecurrenceType.NONE) {
                        val recLabel = when (task.recurrenceType) {
                            RecurrenceType.DAILY -> stringResource(R.string.recurrence_daily)
                            RecurrenceType.WEEKLY -> stringResource(R.string.recurrence_weekly)
                            RecurrenceType.MONTHLY -> stringResource(R.string.recurrence_monthly)
                            RecurrenceType.NONE -> ""
                        }
                        MetaPill(
                            icon = Icons.Rounded.Repeat,
                            label = recLabel,
                            tint = MaterialTheme.colorScheme.secondary,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            IconButton(
                onClick = onDeleteRequest,
                modifier = Modifier.testTag("task_delete_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_task),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MetaPill(
    icon: ImageVector?,
    label: String,
    tint: Color,
    containerColor: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1
        )
    }
}

/**
 * Native bilingual Jalali (Persian) / Gregorian (English) date picker dialog.
 */
@Composable
fun PlantiDatePickerDialog(
    initialEpochDay: Long,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val initialYearMonth = remember(initialEpochDay, isPersian) {
        PlantiCalendarEngine.yearMonthOf(initialEpochDay, isPersian)
    }
    var displayYear by remember { mutableIntStateOf(initialYearMonth.first) }
    var displayMonth by remember { mutableIntStateOf(initialYearMonth.second) }
    var selectedEpochDay by remember { mutableLongStateOf(initialEpochDay) }
    val todayEpoch = remember { PlantiCalendarEngine.todayEpochDay() }

    val cells = remember(displayYear, displayMonth, isPersian) {
        PlantiCalendarEngine.buildMonthGrid(displayYear, displayMonth, isPersian)
    }
    val headers = remember(isPersian) { PlantiCalendarEngine.weekdayHeaders(isPersian) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column {
                Text(
                    text = stringResource(R.string.picker_select_date),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = PlantiCalendarEngine.formatFullDate(selectedEpochDay, isPersian),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val (ny, nm) = PlantiCalendarEngine.shiftMonth(displayYear, displayMonth, -1)
                            displayYear = ny
                            displayMonth = nm
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.calendar_prev_month)
                        )
                    }
                    Text(
                        text = PlantiCalendarEngine.formatMonthYear(displayYear, displayMonth, isPersian),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            val (ny, nm) = PlantiCalendarEngine.shiftMonth(displayYear, displayMonth, 1)
                            displayYear = ny
                            displayMonth = nm
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.calendar_next_month)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    headers.forEach { dayLabel ->
                        Text(
                            text = dayLabel,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                cells.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { dayEpoch ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            dayEpoch == null -> Color.Transparent
                                            dayEpoch == selectedEpochDay -> MaterialTheme.colorScheme.primary
                                            dayEpoch == todayEpoch -> MaterialTheme.colorScheme.primaryContainer
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable(enabled = dayEpoch != null) {
                                        if (dayEpoch != null) selectedEpochDay = dayEpoch
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (dayEpoch != null) {
                                    val dayNum = PlantiCalendarEngine.dayNumberInLocale(dayEpoch, isPersian)
                                    Text(
                                        text = PlantiCalendarEngine.formatNumber(dayNum, isPersian),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (dayEpoch == selectedEpochDay || dayEpoch == todayEpoch) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        },
                                        color = when {
                                            dayEpoch == selectedEpochDay -> MaterialTheme.colorScheme.onPrimary
                                            dayEpoch == todayEpoch -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onDateSelected(selectedEpochDay) }) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

/**
 * Clean bilingual 24-hour time picker dialog with quick preset chips.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlantiTimePickerDialog(
    initialMinutes: Int,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onTimeSelected: (Int) -> Unit
) {
    var hour by remember { mutableIntStateOf((initialMinutes.coerceIn(0, 1439)) / 60) }
    var minute by remember { mutableIntStateOf((initialMinutes.coerceIn(0, 1439)) % 60) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = { Text(stringResource(R.string.picker_select_time)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = PlantiCalendarEngine.formatTime(hour * 60 + minute, isPersian),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeStepperColumn(
                        label = stringResource(R.string.picker_hour),
                        valueText = PlantiCalendarEngine.localizeDigits(hour.toString().padStart(2, '0'), isPersian),
                        onIncrement = { hour = (hour + 1) % 24 },
                        onDecrement = { hour = (hour + 23) % 24 }
                    )
                    Text(":", style = MaterialTheme.typography.headlineMedium)
                    TimeStepperColumn(
                        label = stringResource(R.string.picker_minute),
                        valueText = PlantiCalendarEngine.localizeDigits(minute.toString().padStart(2, '0'), isPersian),
                        onIncrement = { minute = (minute + 5) % 60 },
                        onDecrement = { minute = (minute + 55) % 60 }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(8 * 60, 9 * 60, 12 * 60, 15 * 60, 18 * 60, 21 * 60).forEach { preset ->
                        AssistChip(
                            onClick = {
                                hour = preset / 60
                                minute = preset % 60
                            },
                            label = { Text(PlantiCalendarEngine.formatTime(preset, isPersian)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onTimeSelected(hour * 60 + minute) }) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun TimeStepperColumn(
    label: String,
    valueText: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                TextButton(onClick = onIncrement) {
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDecrement) {
                    Text("−", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
