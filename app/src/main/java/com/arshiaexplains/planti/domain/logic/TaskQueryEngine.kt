package com.arshiaexplains.planti.domain.logic

import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority

enum class CompletionFilter {
    ALL,
    PENDING,
    COMPLETED
}

enum class DateFilterScope {
    ALL,
    TODAY,
    UPCOMING,
    OVERDUE
}

enum class TaskSortOption {
    DUE_DATE,
    PRIORITY,
    CREATED_DATE
}

data class TaskFilterState(
    val searchQuery: String = "",
    val categoryId: Long? = null,
    val priority: TaskPriority? = null,
    val completionFilter: CompletionFilter = CompletionFilter.ALL,
    val dateScope: DateFilterScope = DateFilterScope.ALL,
    val specificEpochDay: Long? = null,
    val sortOption: TaskSortOption = TaskSortOption.DUE_DATE
)

object TaskQueryEngine {

    fun filterAndSort(
        tasks: List<TaskEntity>,
        filter: TaskFilterState,
        todayEpochDay: Long
    ): List<TaskEntity> {
        val trimmedQuery = filter.searchQuery.trim()
        val filtered = tasks.filter { task ->
            val matchesQuery = trimmedQuery.isEmpty() ||
                task.title.contains(trimmedQuery, ignoreCase = true) ||
                task.description.contains(trimmedQuery, ignoreCase = true) ||
                task.notes.contains(trimmedQuery, ignoreCase = true)

            val matchesCategory = filter.categoryId == null || task.categoryId == filter.categoryId
            val matchesPriority = filter.priority == null || task.priority == filter.priority

            val matchesCompletion = when (filter.completionFilter) {
                CompletionFilter.ALL -> true
                CompletionFilter.PENDING -> !task.isCompleted
                CompletionFilter.COMPLETED -> task.isCompleted
            }

            val matchesDate = if (filter.specificEpochDay != null) {
                task.dueEpochDay == filter.specificEpochDay
            } else {
                when (filter.dateScope) {
                    DateFilterScope.ALL -> true
                    DateFilterScope.TODAY -> task.dueEpochDay == todayEpochDay
                    DateFilterScope.UPCOMING -> task.dueEpochDay > todayEpochDay && !task.isCompleted
                    DateFilterScope.OVERDUE -> task.dueEpochDay < todayEpochDay && !task.isCompleted
                }
            }

            matchesQuery && matchesCategory && matchesPriority && matchesCompletion && matchesDate
        }

        val comparator: Comparator<TaskEntity> = when (filter.sortOption) {
            TaskSortOption.DUE_DATE -> compareBy<TaskEntity>(
                { it.isCompleted },
                { it.dueEpochDay },
                { it.startTimeMinutes ?: Int.MAX_VALUE },
                { -it.priority.weight },
                { -it.createdAtEpochMillis }
            )
            TaskSortOption.PRIORITY -> compareBy<TaskEntity>(
                { it.isCompleted },
                { -it.priority.weight },
                { it.dueEpochDay },
                { -it.createdAtEpochMillis }
            )
            TaskSortOption.CREATED_DATE -> compareBy<TaskEntity>(
                { it.isCompleted },
                { -it.createdAtEpochMillis },
                { it.dueEpochDay }
            )
        }

        return filtered.sortedWith(comparator)
    }
}
