package com.arshiaexplains.planti.domain.logic

import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority

data class DailyCompletionSummary(
    val epochDay: Long,
    val totalCount: Int,
    val completedCount: Int,
    val pendingCount: Int,
    val completionRatio: Float,
    val completionPercent: Int
)

data class DayProgressPoint(
    val epochDay: Long,
    val totalScheduled: Int,
    val completedCount: Int,
    val ratio: Float
)

data class WeekBucketProgress(
    val weekIndexFromOldest: Int,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val totalCount: Int,
    val completedCount: Int,
    val ratio: Float
)

data class CategoryStat(
    val category: CategoryEntity,
    val totalCount: Int,
    val completedCount: Int,
    val shareRatio: Float
)

data class PriorityStat(
    val priority: TaskPriority,
    val totalCount: Int,
    val completedCount: Int,
    val shareRatio: Float
)

data class ProductivityHistoryItem(
    val epochDay: Long,
    val completedCount: Int,
    val scheduledCount: Int
)

data class StatisticsSnapshot(
    val totalTasks: Int,
    val completedTasks: Int,
    val pendingTasks: Int,
    val overallCompletionPercent: Int,
    val dailySummary: DailyCompletionSummary,
    val weeklyPoints: List<DayProgressPoint>,
    val weeklyCompletionPercent: Int,
    val monthlyBuckets: List<WeekBucketProgress>,
    val monthlyCompletionPercent: Int,
    val categoryStats: List<CategoryStat>,
    val priorityStats: List<PriorityStat>,
    val productivityHistory: List<ProductivityHistoryItem>,
    val currentStreakDays: Int
)

/**
 * Pure analytics engine computing all metrics strictly from real local Room records.
 */
object StatisticsCalculator {

    fun calculate(
        tasks: List<TaskEntity>,
        categories: List<CategoryEntity>,
        todayEpochDay: Long
    ): StatisticsSnapshot {
        val total = tasks.size
        val completed = tasks.count { it.isCompleted }
        val pending = total - completed
        val overallPercent = if (total == 0) 0 else ((completed * 100f) / total).toInt().coerceIn(0, 100)

        val todaySummary = calculateForDay(tasks, todayEpochDay)

        // Last 7 days (oldest -> today)
        val weeklyPoints = (6 downTo 0).map { offset ->
            val day = todayEpochDay - offset
            val scheduled = tasks.count { it.dueEpochDay == day }
            val done = tasks.count {
                (it.isCompleted && (it.completedEpochDay ?: it.dueEpochDay) == day) ||
                    (it.isCompleted && it.dueEpochDay == day && it.completedEpochDay == null)
            }
            val denom = maxOf(scheduled, done)
            DayProgressPoint(
                epochDay = day,
                totalScheduled = scheduled,
                completedCount = done,
                ratio = if (denom == 0) 0f else (done.toFloat() / denom).coerceIn(0f, 1f)
            )
        }
        val weeklyTotal = weeklyPoints.sumOf { maxOf(it.totalScheduled, it.completedCount) }
        val weeklyDone = weeklyPoints.sumOf { it.completedCount }
        val weeklyPercent = if (weeklyTotal == 0) 0 else ((weeklyDone * 100f) / weeklyTotal).toInt().coerceIn(0, 100)

        // Last 28 days grouped into 4 weekly buckets (Month Progress)
        val monthlyBuckets = (3 downTo 0).map { reverseIdx ->
            val bucketEnd = todayEpochDay - (reverseIdx * 7L)
            val bucketStart = bucketEnd - 6L
            val inRange = tasks.filter { it.dueEpochDay in bucketStart..bucketEnd }
            val bucketCompleted = inRange.count { it.isCompleted }
            val bucketTotal = inRange.size
            WeekBucketProgress(
                weekIndexFromOldest = 3 - reverseIdx,
                startEpochDay = bucketStart,
                endEpochDay = bucketEnd,
                totalCount = bucketTotal,
                completedCount = bucketCompleted,
                ratio = if (bucketTotal == 0) 0f else (bucketCompleted.toFloat() / bucketTotal).coerceIn(0f, 1f)
            )
        }
        val monthlyTotal = monthlyBuckets.sumOf { it.totalCount }
        val monthlyDone = monthlyBuckets.sumOf { it.completedCount }
        val monthlyPercent = if (monthlyTotal == 0) 0 else ((monthlyDone * 100f) / monthlyTotal).toInt().coerceIn(0, 100)

        // Category distribution
        val categoryStats = categories.map { category ->
            val catTasks = tasks.filter { it.categoryId == category.id }
            CategoryStat(
                category = category,
                totalCount = catTasks.size,
                completedCount = catTasks.count { it.isCompleted },
                shareRatio = if (total == 0) 0f else catTasks.size.toFloat() / total
            )
        }.filter { it.totalCount > 0 }
            .sortedByDescending { it.totalCount }

        // Priority distribution
        val priorityStats = listOf(TaskPriority.HIGH, TaskPriority.MEDIUM, TaskPriority.LOW).map { priority ->
            val pTasks = tasks.filter { it.priority == priority }
            PriorityStat(
                priority = priority,
                totalCount = pTasks.size,
                completedCount = pTasks.count { it.isCompleted },
                shareRatio = if (total == 0) 0f else pTasks.size.toFloat() / total
            )
        }

        // Productivity history (days with any completed or scheduled activity in last 14 days, newest first)
        val productivityHistory = (0..13).mapNotNull { offset ->
            val day = todayEpochDay - offset
            val done = tasks.count { it.isCompleted && (it.completedEpochDay ?: it.dueEpochDay) == day }
            val scheduled = tasks.count { it.dueEpochDay == day }
            if (done > 0 || scheduled > 0) {
                ProductivityHistoryItem(
                    epochDay = day,
                    completedCount = done,
                    scheduledCount = scheduled
                )
            } else {
                null
            }
        }

        // Consecutive days with >= 1 completed task ending today (or yesterday if today has none yet)
        val completedDaysSet = tasks
            .filter { it.isCompleted }
            .map { it.completedEpochDay ?: it.dueEpochDay }
            .toSet()

        var streak = 0
        var probeDay = if (completedDaysSet.contains(todayEpochDay)) todayEpochDay else todayEpochDay - 1L
        while (completedDaysSet.contains(probeDay)) {
            streak++
            probeDay--
        }

        return StatisticsSnapshot(
            totalTasks = total,
            completedTasks = completed,
            pendingTasks = pending,
            overallCompletionPercent = overallPercent,
            dailySummary = todaySummary,
            weeklyPoints = weeklyPoints,
            weeklyCompletionPercent = weeklyPercent,
            monthlyBuckets = monthlyBuckets,
            monthlyCompletionPercent = monthlyPercent,
            categoryStats = categoryStats,
            priorityStats = priorityStats,
            productivityHistory = productivityHistory,
            currentStreakDays = streak
        )
    }

    fun calculateForDay(tasks: List<TaskEntity>, epochDay: Long): DailyCompletionSummary {
        val dayTasks = tasks.filter { it.dueEpochDay == epochDay }
        val total = dayTasks.size
        val completed = dayTasks.count { it.isCompleted }
        val pending = total - completed
        val ratio = if (total == 0) 0f else (completed.toFloat() / total).coerceIn(0f, 1f)
        val percent = (ratio * 100f).toInt().coerceIn(0, 100)
        return DailyCompletionSummary(
            epochDay = epochDay,
            totalCount = total,
            completedCount = completed,
            pendingCount = pending,
            completionRatio = ratio,
            completionPercent = percent
        )
    }
}
