package com.arshiaexplains.planti.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens
import com.arshiaexplains.planti.ui.theme.SemanticDanger
import com.arshiaexplains.planti.ui.theme.parseHexColorOrDefault

@Composable
fun SectionSurfaceCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        elevated = elevated,
        shadowElevation = if (elevated) 12.dp else 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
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
    val glass = LocalLiquidGlassTokens.current
    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 7.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.22f else 0.14f))
                    .border(
                        width = 1.dp,
                        brush = glass.glossyBorderBrush(accent = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(22.dp)
                    ),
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
    val glass = LocalLiquidGlassTokens.current
    val accentColor = parseHexColorOrDefault(
        task.customColorHex ?: category?.colorHex,
        MaterialTheme.colorScheme.primary
    )
    val isOverdue = !task.isCompleted && task.dueEpochDay < todayEpochDay
    val checkBg by animateColorAsState(
        targetValue = if (task.isCompleted) accentColor else glass.surfaceSubtle,
        label = "taskCheckBg"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (task.isCompleted) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "taskCheckScale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.72f else 1f,
        label = "taskContentAlpha"
    )

    LiquidGlassInteractiveCard(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(22.dp),
        elevated = !task.isCompleted,
        shadowElevation = if (task.isCompleted) 3.dp else 8.dp,
        accentBorderColor = if (isOverdue) SemanticDanger else null,
        tintOverlay = if (task.isCompleted) {
            MaterialTheme.colorScheme.onSurface.copy(alpha = if (glass.isDark) 0.04f else 0.03f)
        } else {
            Color.Transparent
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Subtle glass accent indicator strip (no harsh orange glow)
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(4.dp)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = if (task.isCompleted) 0.35f else 0.92f))
            )

            Spacer(modifier = Modifier.width(4.dp))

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
                        .graphicsLayer {
                            scaleX = checkScale
                            scaleY = checkScale
                        }
                        .clip(CircleShape)
                        .background(checkBg)
                        .border(
                            width = if (task.isCompleted) 1.5.dp else 1.8.dp,
                            color = if (task.isCompleted) {
                                Color.White.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.88f)
                            },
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

            Spacer(modifier = Modifier.width(4.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 10.dp, bottom = 2.dp)
                    .graphicsLayer { alpha = contentAlpha }
            ) {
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
                            SemanticDanger.copy(alpha = 0.14f)
                        } else {
                            glass.surfaceSubtle
                        },
                        borderColor = if (isOverdue) SemanticDanger.copy(alpha = 0.35f) else glass.borderMid
                    )

                    // Start time badge
                    task.startTimeMinutes?.let { startMin ->
                        MetaPill(
                            icon = Icons.Rounded.Schedule,
                            label = PlantiCalendarEngine.formatTime(startMin, isPersian),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            containerColor = glass.surfaceSubtle,
                            borderColor = glass.borderMid
                        )
                    }

                    // Reminder badge
                    if (task.reminderEnabled && task.reminderTimeMinutes != null) {
                        MetaPill(
                            icon = Icons.Rounded.Alarm,
                            label = PlantiCalendarEngine.formatTime(task.reminderTimeMinutes, isPersian),
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.22f else 0.13f),
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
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
                        containerColor = pColor.copy(alpha = if (glass.isDark) 0.20f else 0.13f),
                        borderColor = pColor.copy(alpha = 0.32f)
                    )

                    // Category badge
                    if (category != null) {
                        val catColor = parseHexColorOrDefault(category.colorHex)
                        MetaPill(
                            icon = CategoryIconCatalog.iconFor(category.iconKey),
                            label = category.resolveDisplayName(context),
                            tint = catColor,
                            containerColor = catColor.copy(alpha = if (glass.isDark) 0.20f else 0.12f),
                            borderColor = catColor.copy(alpha = 0.30f)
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
                            containerColor = glass.surfaceSubtle,
                            borderColor = glass.borderMid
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
    containerColor: Color,
    borderColor: Color = Color.Transparent
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(containerColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(width = 0.8.dp, color = borderColor, shape = shape)
                } else {
                    Modifier
                }
            )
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Native bilingual Jalali (Persian) / Gregorian (English) date picker dialog in Liquid Glass style.
 */
@Composable
fun PlantiDatePickerDialog(
    initialEpochDay: Long,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val glass = LocalLiquidGlassTokens.current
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

    LiquidGlassDialog(
        onDismissRequest = onDismiss,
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
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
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
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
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
                            val isSelected = dayEpoch == selectedEpochDay
                            val isToday = dayEpoch == todayEpoch
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            dayEpoch == null -> Color.Transparent
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.22f else 0.16f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(
                                                width = 1.dp,
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                                shape = CircleShape
                                            )
                                        } else Modifier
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
                                        fontWeight = if (isSelected || isToday) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        },
                                        color = when {
                                            isSelected -> Color.White
                                            isToday -> MaterialTheme.colorScheme.primary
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
            Button(
                onClick = { onDateSelected(selectedEpochDay) },
                shape = RoundedCornerShape(14.dp)
            ) {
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
 * Clean bilingual 24-hour time picker dialog with Liquid Glass surfaces and preset chips.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlantiTimePickerDialog(
    initialMinutes: Int,
    isPersian: Boolean,
    onDismiss: () -> Unit,
    onTimeSelected: (Int) -> Unit
) {
    val glass = LocalLiquidGlassTokens.current
    var hour by remember { mutableIntStateOf((initialMinutes.coerceIn(0, 1439)) / 60) }
    var minute by remember { mutableIntStateOf((initialMinutes.coerceIn(0, 1439)) % 60) }

    LiquidGlassDialog(
        onDismissRequest = onDismiss,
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
                    Text(
                        text = ":",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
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
                            label = { Text(PlantiCalendarEngine.formatTime(preset, isPersian)) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = glass.surfaceChipUnselected,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.dp, glass.borderMid)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onTimeSelected(hour * 60 + minute) },
                shape = RoundedCornerShape(14.dp)
            ) {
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
        LiquidGlassSurface(
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 4.dp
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
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = onDecrement) {
                    Text("−", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
