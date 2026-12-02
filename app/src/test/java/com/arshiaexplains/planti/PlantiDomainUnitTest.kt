package com.arshiaexplains.planti

import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.RecurrenceType
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.domain.logic.CompletionFilter
import com.arshiaexplains.planti.domain.logic.DateFilterScope
import com.arshiaexplains.planti.domain.logic.RecurrenceEngine
import com.arshiaexplains.planti.domain.logic.StatisticsCalculator
import com.arshiaexplains.planti.domain.logic.TaskFilterState
import com.arshiaexplains.planti.domain.logic.TaskQueryEngine
import com.arshiaexplains.planti.domain.logic.TaskSortOption
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantiDomainUnitTest {

    @Test
    fun `gregorian to jalali conversion matches known Nowruz dates and roundtrips`() {
        // 2024-03-20 = 1403/01/01 (Nowruz 1403)
        val nowruz1403 = PlantiCalendarEngine.gregorianToJalali(2024, 3, 20)
        assertEquals(1403, nowruz1403.year)
        assertEquals(1, nowruz1403.month)
        assertEquals(1, nowruz1403.day)

        val backGreg = PlantiCalendarEngine.jalaliToGregorian(1403, 1, 1)
        assertEquals(2024, backGreg.year)
        assertEquals(3, backGreg.month)
        assertEquals(20, backGreg.day)

        // 2025-03-21 = 1404/01/01 (since 1403 is a Jalali leap year with 30 Esfand)
        val nowruz1404 = PlantiCalendarEngine.gregorianToJalali(2025, 3, 21)
        assertEquals(1404, nowruz1404.year)
        assertEquals(1, nowruz1404.month)
        assertEquals(1, nowruz1404.day)
        assertTrue(PlantiCalendarEngine.isJalaliLeapYear(1403))
        assertEquals(30, PlantiCalendarEngine.jalaliDaysInMonth(1403, 12))
    }

    @Test
    fun `epochDay roundtrips cleanly across leap years and timezones`() {
        val epochDay = PlantiCalendarEngine.gregorianToEpochDay(2024, 2, 29)
        val g = PlantiCalendarEngine.epochDayToGregorian(epochDay)
        assertEquals(2024, g.year)
        assertEquals(2, g.month)
        assertEquals(29, g.day)

        val tehranTz = TimeZone.getTimeZone("Asia/Tehran")
        val utcTz = TimeZone.getTimeZone("UTC")
        val millisTehran = PlantiCalendarEngine.toEpochMillis(epochDay, 9 * 60 + 30, tehranTz)
        val millisUtc = PlantiCalendarEngine.toEpochMillis(epochDay, 9 * 60 + 30, utcTz)
        // Tehran is UTC+03:30 (210 minutes ahead), so 09:30 Tehran occurs earlier than 09:30 UTC
        assertEquals(210 * 60_000L, millisUtc - millisTehran)

        // Verify DST-observing timezone offset differs between winter and summer
        val nyTz = TimeZone.getTimeZone("America/New_York")
        val winterDay = PlantiCalendarEngine.gregorianToEpochDay(2026, 1, 15)
        val summerDay = PlantiCalendarEngine.gregorianToEpochDay(2026, 7, 15)
        val winterDiff = PlantiCalendarEngine.toEpochMillis(winterDay, 12 * 60, nyTz) -
            PlantiCalendarEngine.toEpochMillis(winterDay, 12 * 60, utcTz)
        val summerDiff = PlantiCalendarEngine.toEpochMillis(summerDay, 12 * 60, nyTz) -
            PlantiCalendarEngine.toEpochMillis(summerDay, 12 * 60, utcTz)
        assertEquals(5 * 60 * 60_000L, winterDiff)
        assertEquals(4 * 60 * 60_000L, summerDiff)
    }

    @Test
    fun `persian digit localization and time formatting work accurately`() {
        assertEquals("۰۹:۰۵", PlantiCalendarEngine.formatTime(9 * 60 + 5, isPersian = true))
        assertEquals("09:05", PlantiCalendarEngine.formatTime(9 * 60 + 5, isPersian = false))
        assertEquals("٪۷۵", PlantiCalendarEngine.formatPercent(75, isPersian = true))
        assertEquals("75%", PlantiCalendarEngine.formatPercent(75, isPersian = false))
    }

    @Test
    fun `recurrence generates daily weekly and monthly Gregorian and Jalali occurrences`() {
        val start = PlantiCalendarEngine.gregorianToEpochDay(2025, 1, 31)
        val dailyTask = TaskEntity(
            id = 10L,
            title = "Daily Standup",
            startEpochDay = start,
            dueEpochDay = start,
            recurrenceType = RecurrenceType.DAILY,
            repeatEndEpochDay = start + 1L,
            isCompleted = true
        )
        val nextDaily = RecurrenceEngine.createNextOccurrence(dailyTask, useJalali = false)
        assertNotNull(nextDaily)
        assertEquals(start + 1L, nextDaily!!.dueEpochDay)
        assertFalse(nextDaily.isCompleted)
        assertEquals(dailyTask.seriesId, nextDaily.seriesId)

        // Completing the second instance exceeds repeatEndEpochDay -> null
        val afterEnd = RecurrenceEngine.createNextOccurrence(nextDaily.copy(isCompleted = true), useJalali = false)
        assertNull(afterEnd)

        // Monthly Gregorian clamping: Jan 31 -> Feb 28 (2025 is non-leap)
        val monthlyTask = dailyTask.copy(recurrenceType = RecurrenceType.MONTHLY, repeatEndEpochDay = null)
        val nextMonthly = RecurrenceEngine.createNextOccurrence(monthlyTask, useJalali = false)
        assertNotNull(nextMonthly)
        val expectedFeb28 = PlantiCalendarEngine.gregorianToEpochDay(2025, 2, 28)
        assertEquals(expectedFeb28, nextMonthly!!.dueEpochDay)

        // Monthly Jalali clamping: Shahrivar 31 (month 6, 31 days) -> Mehr 30 (month 7, 30 days)
        val shahrivar31 = PlantiCalendarEngine.jalaliToEpochDay(1404, 6, 31)
        val jalaliMonthly = dailyTask.copy(
            startEpochDay = shahrivar31,
            dueEpochDay = shahrivar31,
            recurrenceType = RecurrenceType.MONTHLY,
            repeatEndEpochDay = null
        )
        val nextJalaliMonthly = RecurrenceEngine.createNextOccurrence(jalaliMonthly, useJalali = true)
        assertNotNull(nextJalaliMonthly)
        val nextJalaliDate = PlantiCalendarEngine.epochDayToJalali(nextJalaliMonthly!!.dueEpochDay)
        assertEquals(1404, nextJalaliDate.year)
        assertEquals(7, nextJalaliDate.month)
        assertEquals(30, nextJalaliDate.day)

        // Weekly recurrence adds exactly 7 days
        val weeklyTask = dailyTask.copy(recurrenceType = RecurrenceType.WEEKLY, repeatEndEpochDay = null)
        val nextWeekly = RecurrenceEngine.createNextOccurrence(weeklyTask, useJalali = false)
        assertEquals(start + 7L, nextWeekly!!.dueEpochDay)
    }

    @Test
    fun `search filtering and sorting produce accurate task ordering across title description and notes`() {
        val today = PlantiCalendarEngine.gregorianToEpochDay(2026, 5, 10)
        val tasks = listOf(
            TaskEntity(id = 1, title = "Write report", description = "Quarterly metrics", notes = "Send to lead", startEpochDay = today, dueEpochDay = today, categoryId = 2L, priority = TaskPriority.HIGH, isCompleted = false, createdAtEpochMillis = 100),
            TaskEntity(id = 2, title = "Buy groceries", description = "Milk and fruit", notes = "Check coupon code", startEpochDay = today + 2, dueEpochDay = today + 2, categoryId = 3L, priority = TaskPriority.LOW, isCompleted = false, createdAtEpochMillis = 300),
            TaskEntity(id = 3, title = "Old review", description = "Metrics follow-up", notes = "", startEpochDay = today - 2, dueEpochDay = today - 2, categoryId = 2L, priority = TaskPriority.MEDIUM, isCompleted = false, createdAtEpochMillis = 200),
            TaskEntity(id = 4, title = "Finished sprint", description = "", notes = "", startEpochDay = today, dueEpochDay = today, categoryId = 2L, priority = TaskPriority.HIGH, isCompleted = true, createdAtEpochMillis = 400)
        )

        // Search in title and description
        val searchMetrics = TaskQueryEngine.filterAndSort(
            tasks,
            TaskFilterState(searchQuery = "metrics"),
            today
        )
        assertEquals(listOf(3L, 1L), searchMetrics.map { it.id })

        // Search in notes
        val searchNotes = TaskQueryEngine.filterAndSort(
            tasks,
            TaskFilterState(searchQuery = "coupon"),
            today
        )
        assertEquals(listOf(2L), searchNotes.map { it.id })

        // Filter overdue & upcoming & category
        val overdue = TaskQueryEngine.filterAndSort(
            tasks,
            TaskFilterState(dateScope = DateFilterScope.OVERDUE),
            today
        )
        assertEquals(listOf(3L), overdue.map { it.id })

        val upcoming = TaskQueryEngine.filterAndSort(
            tasks,
            TaskFilterState(dateScope = DateFilterScope.UPCOMING),
            today
        )
        assertEquals(listOf(2L), upcoming.map { it.id })

        // Filter completed
        val completed = TaskQueryEngine.filterAndSort(
            tasks,
            TaskFilterState(completionFilter = CompletionFilter.COMPLETED),
            today
        )
        assertEquals(listOf(4L), completed.map { it.id })

        // Sort by priority (pending high -> medium -> low, completed last)
        val byPriority = TaskQueryEngine.filterAndSort(
            tasks,
            TaskFilterState(sortOption = TaskSortOption.PRIORITY),
            today
        )
        assertEquals(listOf(1L, 3L, 2L, 4L), byPriority.map { it.id })

        // Sort by created date (newest pending first, completed last)
        val byCreated = TaskQueryEngine.filterAndSort(
            tasks,
            TaskFilterState(sortOption = TaskSortOption.CREATED_DATE),
            today
        )
        assertEquals(listOf(2L, 3L, 1L, 4L), byCreated.map { it.id })
    }

    @Test
    fun `statistics calculator computes real metrics and handles empty database safely`() {
        val today = PlantiCalendarEngine.gregorianToEpochDay(2026, 5, 10)
        val categories = CategoryEntity.builtInDefaults()

        val emptyStats = StatisticsCalculator.calculate(emptyList(), categories, today)
        assertEquals(0, emptyStats.totalTasks)
        assertEquals(0, emptyStats.overallCompletionPercent)
        assertEquals(0, emptyStats.currentStreakDays)

        val tasks = listOf(
            TaskEntity(id = 1, title = "T1", startEpochDay = today, dueEpochDay = today, categoryId = 2L, priority = TaskPriority.HIGH, isCompleted = true, completedEpochDay = today),
            TaskEntity(id = 2, title = "T2", startEpochDay = today, dueEpochDay = today, categoryId = 2L, priority = TaskPriority.MEDIUM, isCompleted = false),
            TaskEntity(id = 3, title = "T3", startEpochDay = today - 1, dueEpochDay = today - 1, categoryId = 4L, priority = TaskPriority.LOW, isCompleted = true, completedEpochDay = today - 1),
            TaskEntity(id = 4, title = "T4", startEpochDay = today - 2, dueEpochDay = today - 2, categoryId = 4L, priority = TaskPriority.HIGH, isCompleted = true, completedEpochDay = today - 2)
        )

        val stats = StatisticsCalculator.calculate(tasks, categories, today)
        assertEquals(4, stats.totalTasks)
        assertEquals(3, stats.completedTasks)
        assertEquals(1, stats.pendingTasks)
        assertEquals(75, stats.overallCompletionPercent)
        assertEquals(50, stats.dailySummary.completionPercent)
        assertEquals(3, stats.currentStreakDays)
        assertEquals(2, stats.categoryStats.size)
        assertEquals(2, stats.priorityStats.first { it.priority == TaskPriority.HIGH }.totalCount)
    }
}
