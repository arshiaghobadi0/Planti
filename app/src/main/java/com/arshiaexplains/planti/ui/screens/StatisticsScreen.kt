package com.arshiaexplains.planti.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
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
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.domain.logic.StatisticsCalculator
import com.arshiaexplains.planti.ui.components.PlantiAmbientGlassBackground
import com.arshiaexplains.planti.ui.components.PlantiEmptyStateCard
import com.arshiaexplains.planti.ui.components.SectionSurfaceCard
import com.arshiaexplains.planti.ui.components.resolveDisplayName
import com.arshiaexplains.planti.ui.components.semanticColor
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens
import com.arshiaexplains.planti.ui.theme.PlantiPrimary
import com.arshiaexplains.planti.ui.theme.PlantiPrimaryDark
import com.arshiaexplains.planti.ui.theme.PlantiPrimaryLight
import com.arshiaexplains.planti.ui.theme.PlantiTheme
import com.arshiaexplains.planti.ui.theme.SemanticSuccess
import com.arshiaexplains.planti.ui.theme.parseHexColorOrDefault
import com.arshiaexplains.planti.ui.viewmodel.PlantiUiState

@Composable
fun StatisticsScreen(
    state: PlantiUiState,
    onAddTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val glass = LocalLiquidGlassTokens.current
    val isPersian = state.settings.language.isPersian
    val stats = state.statistics
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val glassTrack = if (glass.isDark) Color.White.copy(alpha = 0.11f) else Color.Black.copy(alpha = 0.08f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("statistics_screen"),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 12.dp,
            bottom = 112.dp + navBottom
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "stats_header") {
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (stats.totalTasks == 0) {
            item(key = "stats_empty") {
                PlantiEmptyStateCard(
                    icon = Icons.Rounded.BarChart,
                    title = stringResource(R.string.stats_empty_title),
                    description = stringResource(R.string.stats_empty_desc),
                    actionLabel = stringResource(R.string.action_add_task),
                    onAction = onAddTask
                )
            }
        } else {
            // Daily Completion & Current Streak
            item(key = "daily_and_streak") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionSurfaceCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        elevated = true
                    ) {
                        Text(
                            text = stringResource(R.string.stats_daily_completion),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = PlantiCalendarEngine.formatPercent(stats.dailySummary.completionPercent, isPersian),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${PlantiCalendarEngine.formatNumber(stats.dailySummary.completedCount, isPersian)} / ${PlantiCalendarEngine.formatNumber(stats.dailySummary.totalCount, isPersian)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    SectionSurfaceCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        elevated = true
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = PlantiPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.stats_streak_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(
                                R.string.stats_streak_days_format,
                                PlantiCalendarEngine.formatNumber(stats.currentStreakDays, isPersian)
                            ),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = PlantiCalendarEngine.formatShortDate(state.todayEpochDay, isPersian),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Completed vs Pending Donut Chart
            item(key = "completed_vs_pending") {
                SectionSurfaceCard(elevated = true) {
                    Text(
                        text = stringResource(R.string.stats_completed_vs_pending),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        val completedRatio = if (stats.totalTasks == 0) 0f else stats.completedTasks.toFloat() / stats.totalTasks
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(glass.surfaceSubtle)
                                .border(1.dp, glass.glossyBorderBrush(), CircleShape)
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val pendingColor = MaterialTheme.colorScheme.primary
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 15.dp.toPx()
                                val inset = stroke / 2f
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                drawArc(
                                    color = pendingColor.copy(alpha = if (glass.isDark) 0.28f else 0.22f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Butt)
                                )
                                drawArc(
                                    color = SemanticSuccess,
                                    startAngle = -90f,
                                    sweepAngle = 360f * completedRatio,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = PlantiCalendarEngine.formatPercent(stats.overallCompletionPercent, isPersian),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DonutLegendRow(
                                color = SemanticSuccess,
                                label = stringResource(R.string.home_completed),
                                value = PlantiCalendarEngine.formatNumber(stats.completedTasks, isPersian)
                            )
                            DonutLegendRow(
                                color = PlantiPrimary,
                                label = stringResource(R.string.home_pending),
                                value = PlantiCalendarEngine.formatNumber(stats.pendingTasks, isPersian)
                            )
                            DonutLegendRow(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                label = stringResource(R.string.home_total),
                                value = PlantiCalendarEngine.formatNumber(stats.totalTasks, isPersian)
                            )
                        }
                    }
                }
            }

            // Weekly Progress (7 Days) Glass Bar Chart
            item(key = "weekly_progress") {
                SectionSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.stats_weekly_progress),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = PlantiCalendarEngine.formatPercent(stats.weeklyCompletionPercent, isPersian),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        stats.weeklyPoints.forEach { point ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = PlantiCalendarEngine.formatNumber(point.completedCount, isPersian),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .width(20.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(glassTrack)
                                        .border(0.75.dp, glass.borderMid, RoundedCornerShape(9.dp)),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(point.ratio.coerceIn(0.06f, 1f))
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(
                                                if (point.completedCount > 0) {
                                                    Brush.verticalGradient(listOf(PlantiPrimaryLight, PlantiPrimary, PlantiPrimaryDark))
                                                } else {
                                                    Brush.verticalGradient(listOf(glass.borderMid, glass.borderBottomEnd))
                                                }
                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = PlantiCalendarEngine.formatWeekdayShort(point.epochDay, isPersian),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Monthly Progress (4 Weeks)
            item(key = "monthly_progress") {
                SectionSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.stats_monthly_progress),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = PlantiCalendarEngine.formatPercent(stats.monthlyCompletionPercent, isPersian),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        stats.monthlyBuckets.forEach { bucket ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.stats_week_label_format, PlantiCalendarEngine.formatNumber(bucket.weekIndexFromOldest + 1, isPersian))} (${PlantiCalendarEngine.formatShortDate(bucket.startEpochDay, isPersian)} – ${PlantiCalendarEngine.formatShortDate(bucket.endEpochDay, isPersian)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${PlantiCalendarEngine.formatNumber(bucket.completedCount, isPersian)}/${PlantiCalendarEngine.formatNumber(bucket.totalCount, isPersian)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { bucket.ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = PlantiPrimary,
                                    trackColor = glassTrack
                                )
                            }
                        }
                    }
                }
            }

            // Category Distribution
            if (stats.categoryStats.isNotEmpty()) {
                item(key = "category_distribution") {
                    SectionSurfaceCard {
                        Text(
                            text = stringResource(R.string.stats_category_distribution),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            stats.categoryStats.forEach { item ->
                                val color = parseHexColorOrDefault(item.category.colorHex)
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = item.category.resolveDisplayName(context),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${PlantiCalendarEngine.formatNumber(item.completedCount, isPersian)}/${PlantiCalendarEngine.formatNumber(item.totalCount, isPersian)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { item.shareRatio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape),
                                        color = color,
                                        trackColor = glassTrack
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Priority Distribution
            item(key = "priority_distribution") {
                SectionSurfaceCard {
                    Text(
                        text = stringResource(R.string.stats_priority_distribution),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        stats.priorityStats.forEach { pStat ->
                            val label = when (pStat.priority) {
                                TaskPriority.HIGH -> stringResource(R.string.priority_high)
                                TaskPriority.MEDIUM -> stringResource(R.string.priority_medium)
                                TaskPriority.LOW -> stringResource(R.string.priority_low)
                            }
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = PlantiCalendarEngine.formatNumber(pStat.totalCount, isPersian),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { pStat.shareRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = pStat.priority.semanticColor(),
                                    trackColor = glassTrack
                                )
                            }
                        }
                    }
                }
            }

            // Productivity History
            if (stats.productivityHistory.isNotEmpty()) {
                item(key = "productivity_history") {
                    SectionSurfaceCard {
                        Text(
                            text = stringResource(R.string.stats_productivity_history),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            stats.productivityHistory.take(7).forEach { row ->
                                val rowShape = RoundedCornerShape(15.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(rowShape)
                                        .background(glass.surfaceSubtle)
                                        .border(0.8.dp, glass.borderMid, rowShape)
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = PlantiCalendarEngine.formatShortDate(row.epochDay, isPersian),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.stats_history_row_format,
                                            PlantiCalendarEngine.formatNumber(row.completedCount, isPersian),
                                            PlantiCalendarEngine.formatNumber(row.scheduledCount, isPersian)
                                        ),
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
    }
}

@Composable
private fun DonutLegendRow(color: Color, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsPreview() {
    val today = PlantiCalendarEngine.todayEpochDay()
    val cats = CategoryEntity.builtInDefaults()
    val sampleTasks = listOf(
        TaskEntity(id = 1, title = "Design review", startEpochDay = today, dueEpochDay = today, categoryId = 2L, priority = TaskPriority.HIGH, isCompleted = true, completedEpochDay = today),
        TaskEntity(id = 2, title = "Morning run", startEpochDay = today - 1, dueEpochDay = today - 1, categoryId = 4L, priority = TaskPriority.MEDIUM, isCompleted = true, completedEpochDay = today - 1),
        TaskEntity(id = 3, title = "Write unit tests", startEpochDay = today, dueEpochDay = today, categoryId = 2L, priority = TaskPriority.HIGH, isCompleted = false)
    )
    PlantiTheme(themeMode = AppThemeMode.DARK, language = AppLanguage.ENGLISH) {
        PlantiAmbientGlassBackground {
            StatisticsScreen(
                state = PlantiUiState(
                    isLoading = false,
                    todayEpochDay = today,
                    allTasks = sampleTasks,
                    categories = cats,
                    statistics = StatisticsCalculator.calculate(sampleTasks, cats, today)
                ),
                onAddTask = {}
            )
        }
    }
}
