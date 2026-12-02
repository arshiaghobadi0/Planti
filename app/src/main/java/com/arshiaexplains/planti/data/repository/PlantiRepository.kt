package com.arshiaexplains.planti.data.repository

import androidx.room.withTransaction
import com.arshiaexplains.planti.data.local.PlantiDatabase
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.domain.logic.RecurrenceEngine
import kotlinx.coroutines.flow.Flow

interface ReminderSyncDelegate {
    suspend fun syncTaskReminder(task: TaskEntity): ReminderScheduleStatus
    suspend fun cancelTaskReminder(taskId: Long)
    suspend fun rescheduleAllReminders()
}

interface WidgetSyncDelegate {
    fun requestWidgetUpdate()
}

sealed class ReminderScheduleStatus {
    data object NotRequested : ReminderScheduleStatus()
    data object ScheduledExact : ReminderScheduleStatus()
    data object ScheduledInexactFallback : ReminderScheduleStatus()
    data object FailedNoPermission : ReminderScheduleStatus()
    data object FailedPastTime : ReminderScheduleStatus()
    data object FailedGloballyDisabled : ReminderScheduleStatus()
    data class FailedError(val message: String) : ReminderScheduleStatus()
}

data class TaskSaveResult(
    val taskId: Long,
    val reminderStatus: ReminderScheduleStatus
)

data class ToggleCompletionResult(
    val updatedTask: TaskEntity,
    val generatedNextOccurrence: TaskEntity?,
    val nextReminderStatus: ReminderScheduleStatus = ReminderScheduleStatus.NotRequested
)

class PlantiRepository(
    private val database: PlantiDatabase,
    private val reminderSyncDelegate: ReminderSyncDelegate? = null,
    private val widgetSyncDelegate: WidgetSyncDelegate? = null
) {
    private val taskDao = database.taskDao()
    private val categoryDao = database.categoryDao()

    val tasksFlow: Flow<List<TaskEntity>> = taskDao.observeAllTasks()
    val categoriesFlow: Flow<List<CategoryEntity>> = categoryDao.observeAllCategories()

    suspend fun ensureBuiltInCategories() {
        categoryDao.insertCategoriesIgnore(CategoryEntity.builtInDefaults())
    }

    suspend fun getAllTasksSnapshot(): List<TaskEntity> = taskDao.getAllTasksSnapshot()

    suspend fun getAllCategoriesSnapshot(): List<CategoryEntity> {
        ensureBuiltInCategories()
        return categoryDao.getAllCategoriesSnapshot()
    }

    suspend fun getTaskById(taskId: Long): TaskEntity? = taskDao.getTaskById(taskId)

    suspend fun getTasksForDaySnapshot(epochDay: Long): List<TaskEntity> =
        taskDao.getTasksForDaySnapshot(epochDay)

    suspend fun getPendingTasksWithReminders(): List<TaskEntity> =
        taskDao.getPendingTasksWithReminders()

    suspend fun saveTask(task: TaskEntity): TaskSaveResult {
        ensureBuiltInCategories()
        val now = System.currentTimeMillis()
        val categoryExists = categoryDao.getCategoryById(task.categoryId) != null
        val safeCategoryId = if (categoryExists) task.categoryId else CategoryEntity.GENERAL_ID

        val safeDueEpochDay = task.dueEpochDay
        val safeStartEpochDay = minOf(task.startEpochDay, safeDueEpochDay)
        val safeRepeatEndEpochDay = task.repeatEndEpochDay?.takeIf { it >= safeDueEpochDay }

        val normalizedTask = task.copy(
            title = task.title.trim(),
            description = task.description.trim(),
            notes = task.notes.trim(),
            startEpochDay = safeStartEpochDay,
            dueEpochDay = safeDueEpochDay,
            repeatEndEpochDay = safeRepeatEndEpochDay,
            categoryId = safeCategoryId,
            updatedAtEpochMillis = now,
            createdAtEpochMillis = if (task.id == 0L) now else task.createdAtEpochMillis
        )

        val savedId = if (normalizedTask.id == 0L) {
            taskDao.insertTask(normalizedTask)
        } else {
            taskDao.updateTask(normalizedTask)
            normalizedTask.id
        }

        val persisted = normalizedTask.copy(id = savedId)
        val reminderStatus = if (persisted.reminderEnabled && !persisted.isCompleted && persisted.reminderTimeMinutes != null) {
            reminderSyncDelegate?.syncTaskReminder(persisted) ?: ReminderScheduleStatus.NotRequested
        } else {
            reminderSyncDelegate?.cancelTaskReminder(savedId)
            ReminderScheduleStatus.NotRequested
        }

        widgetSyncDelegate?.requestWidgetUpdate()
        return TaskSaveResult(taskId = savedId, reminderStatus = reminderStatus)
    }

    suspend fun toggleTaskCompletion(
        taskId: Long,
        useJalaliForRecurrence: Boolean,
        todayEpochDay: Long = PlantiCalendarEngine.todayEpochDay(),
        nowMillis: Long = System.currentTimeMillis()
    ): ToggleCompletionResult? {
        val current = taskDao.getTaskById(taskId) ?: return null
        val markingCompleted = !current.isCompleted

        val updated = current.copy(
            isCompleted = markingCompleted,
            completedAtEpochMillis = if (markingCompleted) nowMillis else null,
            completedEpochDay = if (markingCompleted) todayEpochDay else null,
            updatedAtEpochMillis = nowMillis
        )

        var nextOccurrence: TaskEntity? = null
        database.withTransaction {
            taskDao.updateTask(updated)
            if (markingCompleted) {
                val candidate = RecurrenceEngine.createNextOccurrence(
                    completedTask = updated,
                    useJalali = useJalaliForRecurrence,
                    nowMillis = nowMillis
                )
                if (candidate != null) {
                    val alreadyExists = taskDao.countBySeriesAndDueDay(
                        seriesId = candidate.seriesId,
                        dueEpochDay = candidate.dueEpochDay
                    ) > 0
                    if (!alreadyExists) {
                        val insertedId = taskDao.insertTask(candidate)
                        nextOccurrence = candidate.copy(id = insertedId)
                    }
                }
            }
        }

        var nextStatus: ReminderScheduleStatus = ReminderScheduleStatus.NotRequested
        if (markingCompleted) {
            reminderSyncDelegate?.cancelTaskReminder(updated.id)
            nextOccurrence?.let { next ->
                if (next.reminderEnabled && next.reminderTimeMinutes != null) {
                    nextStatus = reminderSyncDelegate?.syncTaskReminder(next)
                        ?: ReminderScheduleStatus.NotRequested
                }
            }
        } else if (updated.reminderEnabled && updated.reminderTimeMinutes != null) {
            reminderSyncDelegate?.syncTaskReminder(updated)
        }

        widgetSyncDelegate?.requestWidgetUpdate()
        return ToggleCompletionResult(
            updatedTask = updated,
            generatedNextOccurrence = nextOccurrence,
            nextReminderStatus = nextStatus
        )
    }

    /**
     * Idempotent completion helper used by notification quick actions so tapping "Complete"
     * on a stale notification never accidentally un-completes an already-completed task.
     */
    suspend fun completeTaskIfPending(
        taskId: Long,
        useJalaliForRecurrence: Boolean,
        todayEpochDay: Long = PlantiCalendarEngine.todayEpochDay(),
        nowMillis: Long = System.currentTimeMillis()
    ): ToggleCompletionResult? {
        val current = taskDao.getTaskById(taskId) ?: return null
        if (current.isCompleted) {
            reminderSyncDelegate?.cancelTaskReminder(taskId)
            return null
        }
        return toggleTaskCompletion(
            taskId = taskId,
            useJalaliForRecurrence = useJalaliForRecurrence,
            todayEpochDay = todayEpochDay,
            nowMillis = nowMillis
        )
    }

    fun notifyWidgetsChanged() {
        widgetSyncDelegate?.requestWidgetUpdate()
    }

    suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTaskById(taskId)
        reminderSyncDelegate?.cancelTaskReminder(taskId)
        widgetSyncDelegate?.requestWidgetUpdate()
    }

    suspend fun createCategory(name: String, colorHex: String, iconKey: String): Long {
        ensureBuiltInCategories()
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Category name must not be empty" }
        val category = CategoryEntity(
            nameKey = null,
            customName = trimmed,
            colorHex = colorHex,
            iconKey = iconKey,
            isBuiltIn = false,
            createdAtEpochMillis = System.currentTimeMillis()
        )
        return categoryDao.insertCategory(category)
    }

    suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.updateCategory(category.copy(customName = category.customName.trim()))
        widgetSyncDelegate?.requestWidgetUpdate()
    }

    /**
     * Safely deletes a category by first reassigning all tasks in that category
     * to the built-in General category inside a single transaction.
     * Built-in General category cannot be deleted.
     */
    suspend fun deleteCategorySafely(categoryId: Long): Boolean {
        if (categoryId == CategoryEntity.GENERAL_ID) return false
        ensureBuiltInCategories()
        database.withTransaction {
            taskDao.reassignCategory(
                oldCategoryId = categoryId,
                fallbackCategoryId = CategoryEntity.GENERAL_ID
            )
            categoryDao.deleteCategoryById(categoryId)
        }
        widgetSyncDelegate?.requestWidgetUpdate()
        return true
    }

    suspend fun clearAllUserData() {
        val existing = taskDao.getAllTasksSnapshot()
        database.withTransaction {
            taskDao.deleteAllTasks()
            categoryDao.deleteCustomCategories()
            categoryDao.insertCategoriesIgnore(CategoryEntity.builtInDefaults())
        }
        existing.forEach { reminderSyncDelegate?.cancelTaskReminder(it.id) }
        widgetSyncDelegate?.requestWidgetUpdate()
    }

    suspend fun restoreData(
        categories: List<CategoryEntity>,
        tasks: List<TaskEntity>,
        replaceExisting: Boolean
    ) {
        val oldTasks = if (replaceExisting) taskDao.getAllTasksSnapshot() else emptyList()

        database.withTransaction {
            if (replaceExisting) {
                taskDao.deleteAllTasks()
                categoryDao.deleteAllCategories()
                categoryDao.insertCategoriesIgnore(CategoryEntity.builtInDefaults())

                val categoryIdMap = mutableMapOf<Long, Long>()
                val existingBuiltIns = categoryDao.getAllCategoriesSnapshot()
                categories.forEach { incoming ->
                    val matchedBuiltIn = incoming.nameKey?.let { key ->
                        existingBuiltIns.firstOrNull { it.nameKey == key }
                    }
                    if (matchedBuiltIn != null) {
                        categoryIdMap[incoming.id] = matchedBuiltIn.id
                        if (incoming.customName.isNotBlank() || incoming.colorHex != matchedBuiltIn.colorHex || incoming.iconKey != matchedBuiltIn.iconKey) {
                            categoryDao.updateCategory(
                                matchedBuiltIn.copy(
                                    customName = incoming.customName,
                                    colorHex = incoming.colorHex,
                                    iconKey = incoming.iconKey
                                )
                            )
                        }
                    } else {
                        val newId = categoryDao.insertCategory(
                            incoming.copy(id = 0L, isBuiltIn = false)
                        )
                        categoryIdMap[incoming.id] = newId
                    }
                }

                val remappedTasks = tasks.map { task ->
                    task.copy(
                        id = 0L,
                        categoryId = categoryIdMap[task.categoryId] ?: CategoryEntity.GENERAL_ID
                    )
                }
                taskDao.insertTasks(remappedTasks)
            } else {
                // Merge mode: keep existing categories/tasks, add non-duplicate imported records
                categoryDao.insertCategoriesIgnore(CategoryEntity.builtInDefaults())
                val currentCategories = categoryDao.getAllCategoriesSnapshot()
                val categoryIdMap = mutableMapOf<Long, Long>()

                categories.forEach { incoming ->
                    val match = currentCategories.firstOrNull { existing ->
                        (incoming.nameKey != null && existing.nameKey == incoming.nameKey) ||
                            (incoming.customName.isNotBlank() && existing.customName.equals(incoming.customName, ignoreCase = true))
                    }
                    if (match != null) {
                        categoryIdMap[incoming.id] = match.id
                    } else {
                        val newId = categoryDao.insertCategory(incoming.copy(id = 0L, isBuiltIn = false))
                        categoryIdMap[incoming.id] = newId
                    }
                }

                val existingTasks = taskDao.getAllTasksSnapshot()
                val existingFingerprints = existingTasks.map { taskFingerprint(it) }.toHashSet()
                val newTasks = tasks.mapNotNull { incoming ->
                    val mappedCategory = categoryIdMap[incoming.categoryId] ?: CategoryEntity.GENERAL_ID
                    val candidate = incoming.copy(id = 0L, categoryId = mappedCategory)
                    val fingerprint = taskFingerprint(candidate)
                    if (existingFingerprints.add(fingerprint)) candidate else null
                }
                if (newTasks.isNotEmpty()) {
                    taskDao.insertTasks(newTasks)
                }
            }
        }

        oldTasks.forEach { reminderSyncDelegate?.cancelTaskReminder(it.id) }
        reminderSyncDelegate?.rescheduleAllReminders()
        widgetSyncDelegate?.requestWidgetUpdate()
    }

    private fun taskFingerprint(task: TaskEntity): String =
        "${task.title.trim().lowercase()}|${task.dueEpochDay}|${task.seriesId}|${task.isCompleted}"
}
