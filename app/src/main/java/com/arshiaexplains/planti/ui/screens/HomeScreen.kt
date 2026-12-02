package com.arshiaexplains.planti.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.domain.logic.StatisticsCalculator
import com.arshiaexplains.planti.ui.components.LiquidGlassDialog
import com.arshiaexplains.planti.ui.components.LiquidGlassInteractiveCard
import com.arshiaexplains.planti.ui.components.LiquidGlassPillBadge
import com.arshiaexplains.planti.ui.components.LiquidGlassSurface
import com.arshiaexplains.planti.ui.components.PlantiAmbientGlassBackground
import com.arshiaexplains.planti.ui.components.PlantiEmptyStateCard
import com.arshiaexplains.planti.ui.components.PlantiLogoBadge
import com.arshiaexplains.planti.ui.components.TaskListCard
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens
import com.arshiaexplains.planti.ui.theme.PlantiPrimary
import com.arshiaexplains.planti.ui.theme.PlantiPrimaryDark
import com.arshiaexplains.planti.ui.theme.PlantiPrimaryLight
import com.arshiaexplains.planti.ui.theme.PlantiTheme
import com.arshiaexplains.planti.ui.theme.SemanticSuccess
import com.arshiaexplains.planti.ui.viewmodel.PlantiUiState

@Composable
fun HomeScreen(
    state: PlantiUiState,
    onQuickAddTask: () -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleComplete: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onSeeAllTasks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPersian = state.settings.language.isPersian
    val glass = LocalLiquidGlassTokens.current
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }
    val daily = state.statistics.dailySummary
    var pendingDeleteTask by remember { mutableStateOf<TaskEntity?>(null) }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val hour = remember { PlantiCalendarEngine.currentHourOfDay() }
    val greetingRes = when (hour) {
        in 5..11 -> R.string.greeting_morning
        in 12..17 -> R.string.greeting_afternoon
        else -> R.string.greeting_evening
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 12.dp,
            bottom = 112.dp + navBottom
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Greeting Header
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    LiquidGlassPillBadge(
                        text = PlantiCalendarEngine.formatFullDate(state.todayEpochDay, isPersian)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(greetingRes),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.greeting_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                PlantiLogoBadge(
                    size = 48.dp,
                    contentDescriptionText = stringResource(R.string.cd_app_logo)
                )
            }
        }

        // Liquid Glass Hero Progress Card
        item(key = "hero_progress") {
            DailyProgressHeroCard(
                totalCount = daily.totalCount,
                completedCount = daily.completedCount,
                pendingCount = daily.pendingCount,
                completionRatio = daily.completionRatio,
                completionPercent = daily.completionPercent,
                isPersian = isPersian
            )
        }

        // Upcoming Reminders
        item(key = "upcoming_reminders") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.home_upcoming_reminders),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (state.upcomingReminders.isEmpty()) {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        shadowElevation = 5.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.home_no_upcoming_reminders),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.upcomingReminders, key = { "rem_${it.id}" }) { task ->
                            LiquidGlassInteractiveCard(
                                onClick = { onEditTask(task) },
                                modifier = Modifier.width(214.dp),
                                shape = RoundedCornerShape(22.dp),
                                elevated = true,
                                shadowElevation = 8.dp
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    MaterialTheme.colorScheme.primary.copy(
                                                        alpha = if (glass.isDark) 0.24f else 0.14f
                                                    )
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Alarm,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = task.reminderTimeMinutes?.let {
                                                PlantiCalendarEngine.formatTime(it, isPersian)
                                            }.orEmpty(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = PlantiCalendarEngine.formatShortDate(task.dueEpochDay, isPersian),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Today's Tasks Header
        item(key = "todays_tasks_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_todays_tasks),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = onSeeAllTasks) {
                    Text(stringResource(R.string.home_see_all))
                }
            }
        }

        if (state.todayTasks.isEmpty()) {
            item(key = "empty_today") {
                PlantiEmptyStateCard(
                    icon = Icons.AutoMirrored.Rounded.PlaylistAddCheck,
                    title = stringResource(R.string.home_empty_today_title),
                    description = stringResource(R.string.home_empty_today_desc),
                    actionLabel = stringResource(R.string.action_add_task),
                    onAction = onQuickAddTask
                )
            }
        } else {
            if (daily.pendingCount == 0 && daily.totalCount > 0) {
                item(key = "all_done_banner") {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        accentBorderColor = SemanticSuccess,
                        tintOverlay = SemanticSuccess.copy(alpha = if (glass.isDark) 0.16f else 0.12f),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TaskAlt,
                                contentDescription = null,
                                tint = SemanticSuccess
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.home_all_done_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SemanticSuccess,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.home_all_done_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            items(state.todayTasks, key = { it.id }) { task ->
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
        LiquidGlassDialog(
            onDismissRequest = { pendingDeleteTask = null },
            title = { Text(stringResource(R.string.editor_delete_confirm_title)) },
            text = {
                Text(stringResource(R.string.editor_delete_confirm_body, taskToDelete.title))
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTask(taskToDelete.id)
                        pendingDeleteTask = null
                    },
                    shape = RoundedCornerShape(14.dp),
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
private fun DailyProgressHeroCard(
    totalCount: Int,
    completedCount: Int,
    pendingCount: Int,
    completionRatio: Float,
    completionPercent: Int,
    isPersian: Boolean
) {
    val glass = LocalLiquidGlassTokens.current
    val animatedProgress by animateFloatAsState(
        targetValue = completionRatio.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "dailyProgressArc"
    )

    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevated = true,
        shadowElevation = 14.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            PlantiPrimary.copy(alpha = if (glass.isDark) 0.16f else 0.11f),
                            Color.Transparent
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.home_daily_progress),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = PlantiPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    R.string.widget_summary_format,
                                    PlantiCalendarEngine.formatNumber(completedCount, isPersian),
                                    PlantiCalendarEngine.formatNumber(totalCount, isPersian)
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Animated circular progress ring inside luminous frosted glass bezel
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(glass.surfaceSubtle)
                            .border(1.dp, glass.glossyBorderBrush(), CircleShape)
                            .padding(5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = if (glass.isDark) {
                            Color.White.copy(alpha = 0.11f)
                        } else {
                            Color.Black.copy(alpha = 0.08f)
                        }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 9.5.dp.toPx()
                            val inset = strokeWidth / 2f
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(PlantiPrimary, PlantiPrimaryLight, PlantiPrimaryDark, PlantiPrimary)
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = PlantiCalendarEngine.formatPercent(completionPercent, isPersian),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Total / Completed / Pending glass KPI pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroMetricPill(
                        label = stringResource(R.string.home_total),
                        value = PlantiCalendarEngine.formatNumber(totalCount, isPersian),
                        accent = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    HeroMetricPill(
                        label = stringResource(R.string.home_completed),
                        value = PlantiCalendarEngine.formatNumber(completedCount, isPersian),
                        accent = SemanticSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    HeroMetricPill(
                        label = stringResource(R.string.home_pending),
                        value = PlantiCalendarEngine.formatNumber(pendingCount, isPersian),
                        accent = PlantiPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassTokens.current
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(glass.surfaceSubtle)
            .border(width = 1.dp, brush = glass.glossyBorderBrush(), shape = shape)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val today = PlantiCalendarEngine.todayEpochDay()
    val cats = CategoryEntity.builtInDefaults()
    val sampleTasks = listOf(
        TaskEntity(
            id = 1L,
            title = "Prepare quarterly product review",
            description = "Finalize design slides and offline roadmap notes",
            startEpochDay = today,
            dueEpochDay = today,
            startTimeMinutes = 9 * 60 + 30,
            reminderTimeMinutes = 9 * 60 + 15,
            reminderEnabled = true,
            categoryId = 2L,
            priority = TaskPriority.HIGH
        ),
        TaskEntity(
            id = 2L,
            title = "30-minute evening walk",
            startEpochDay = today,
            dueEpochDay = today,
            categoryId = 4L,
            priority = TaskPriority.LOW,
            isCompleted = true,
            completedEpochDay = today
        )
    )
    PlantiTheme(themeMode = AppThemeMode.DARK, language = AppLanguage.ENGLISH) {
        PlantiAmbientGlassBackground {
            HomeScreen(
                state = PlantiUiState(
                    isLoading = false,
                    todayEpochDay = today,
                    allTasks = sampleTasks,
                    todayTasks = sampleTasks,
                    upcomingReminders = listOf(sampleTasks.first()),
                    categories = cats,
                    statistics = StatisticsCalculator.calculate(sampleTasks, cats, today)
                ),
                onQuickAddTask = {},
                onEditTask = {},
                onToggleComplete = {},
                onDeleteTask = {},
                onSeeAllTasks = {}
            )
        }
    }
}
