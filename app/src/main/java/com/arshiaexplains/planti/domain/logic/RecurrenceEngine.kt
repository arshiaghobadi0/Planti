package com.arshiaexplains.planti.domain.logic

import com.arshiaexplains.planti.data.local.entity.RecurrenceType
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine

/**
 * Generates the next pending occurrence when a recurring task is completed,
 * preserving the completed instance in Room for accurate statistics and history.
 */
object RecurrenceEngine {

    fun computeNextDueEpochDay(
        currentDueEpochDay: Long,
        recurrenceType: RecurrenceType,
        useJalali: Boolean
    ): Long? {
        return when (recurrenceType) {
            RecurrenceType.NONE -> null
            RecurrenceType.DAILY -> currentDueEpochDay + 1L
            RecurrenceType.WEEKLY -> currentDueEpochDay + 7L
            RecurrenceType.MONTHLY -> PlantiCalendarEngine.addMonths(
                epochDay = currentDueEpochDay,
                months = 1,
                useJalali = useJalali
            )
        }
    }

    fun createNextOccurrence(
        completedTask: TaskEntity,
        useJalali: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): TaskEntity? {
        if (completedTask.recurrenceType == RecurrenceType.NONE) return null

        val nextDue = computeNextDueEpochDay(
            currentDueEpochDay = completedTask.dueEpochDay,
            recurrenceType = completedTask.recurrenceType,
            useJalali = useJalali
        ) ?: return null

        val repeatEnd = completedTask.repeatEndEpochDay
        if (repeatEnd != null && nextDue > repeatEnd) {
            return null
        }

        val durationDays = (completedTask.dueEpochDay - completedTask.startEpochDay).coerceAtLeast(0L)
        val nextStart = nextDue - durationDays

        return completedTask.copy(
            id = 0L,
            startEpochDay = nextStart,
            dueEpochDay = nextDue,
            isCompleted = false,
            completedAtEpochMillis = null,
            completedEpochDay = null,
            createdAtEpochMillis = nowMillis,
            updatedAtEpochMillis = nowMillis
        )
    }
}
