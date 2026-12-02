package com.arshiaexplains.planti.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.backup.BackupErrorReason
import com.arshiaexplains.planti.backup.BackupParseResult
import com.arshiaexplains.planti.backup.PlantiBackupManager
import com.arshiaexplains.planti.backup.PlantiBackupPayload
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.data.preferences.PlantiPreferences
import com.arshiaexplains.planti.data.preferences.UserSettings
import com.arshiaexplains.planti.data.repository.PlantiRepository
import com.arshiaexplains.planti.data.repository.ReminderScheduleStatus
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.domain.logic.CompletionFilter
import com.arshiaexplains.planti.domain.logic.DateFilterScope
import com.arshiaexplains.planti.domain.logic.StatisticsCalculator
import com.arshiaexplains.planti.domain.logic.StatisticsSnapshot
import com.arshiaexplains.planti.domain.logic.TaskFilterState
import com.arshiaexplains.planti.domain.logic.TaskQueryEngine
import com.arshiaexplains.planti.domain.logic.TaskSortOption
import com.arshiaexplains.planti.reminder.PlantiReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PlantiUiState(
    val isLoading: Boolean = true,
    val settings: UserSettings = UserSettings(),
    val todayEpochDay: Long = PlantiCalendarEngine.todayEpochDay(),
    val allTasks: List<TaskEntity> = emptyList(),
    val filteredTasks: List<TaskEntity> = emptyList(),
    val todayTasks: List<TaskEntity> = emptyList(),
    val upcomingReminders: List<TaskEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val statistics: StatisticsSnapshot = StatisticsCalculator.calculate(emptyList(), emptyList(), PlantiCalendarEngine.todayEpochDay()),
    val filterState: TaskFilterState = TaskFilterState(),
    val isSavingTask: Boolean = false
)

sealed class UiFeedbackEvent {
    data class StringResMessage(val resId: Int) : UiFeedbackEvent()
    data class RawMessage(val text: String) : UiFeedbackEvent()
}

class PlantiViewModel(
    private val repository: PlantiRepository,
    private val preferences: PlantiPreferences,
    private val reminderScheduler: PlantiReminderScheduler? = null
) : ViewModel() {

    private val _filterState = MutableStateFlow(TaskFilterState())
    private val _isSavingTask = MutableStateFlow(false)
    private val _todayEpochDay = MutableStateFlow(PlantiCalendarEngine.todayEpochDay())

    private val _pendingRestorePayload = MutableStateFlow<PlantiBackupPayload?>(null)
    val pendingRestorePayload: StateFlow<PlantiBackupPayload?> = _pendingRestorePayload.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _feedbackEvents = MutableSharedFlow<UiFeedbackEvent>(extraBufferCapacity = 8)
    val feedbackEvents: SharedFlow<UiFeedbackEvent> = _feedbackEvents.asSharedFlow()

    private var hasEvaluatedInitialLock = false

    val uiState: StateFlow<PlantiUiState> = combine(
        repository.tasksFlow,
        repository.categoriesFlow,
        preferences.settingsFlow,
        _filterState,
        combine(_isSavingTask, _todayEpochDay) { saving, today -> saving to today }
    ) { tasks, categories, settings, filter, (isSaving, today) ->
        if (!hasEvaluatedInitialLock) {
            hasEvaluatedInitialLock = true
            if (settings.biometricLockEnabled) {
                _isLocked.value = true
            }
        }

        val todayTasks = tasks
            .filter { it.dueEpochDay == today }
            .sortedWith(
                compareBy<TaskEntity>(
                    { it.isCompleted },
                    { it.startTimeMinutes ?: Int.MAX_VALUE },
                    { -it.priority.weight }
                )
            )

        val nowMinutes = PlantiCalendarEngine.currentMinutesOfDay()
        val upcomingReminders = tasks
            .filter { task ->
                !task.isCompleted &&
                    task.reminderEnabled &&
                    task.reminderTimeMinutes != null &&
                    (task.dueEpochDay > today || (task.dueEpochDay == today && task.reminderTimeMinutes >= nowMinutes))
            }
            .sortedWith(compareBy<TaskEntity>({ it.dueEpochDay }, { it.reminderTimeMinutes ?: 0 }))
            .take(5)

        val filtered = TaskQueryEngine.filterAndSort(tasks, filter, today)
        val stats = StatisticsCalculator.calculate(tasks, categories, today)

        PlantiUiState(
            isLoading = false,
            settings = settings,
            todayEpochDay = today,
            allTasks = tasks,
            filteredTasks = filtered,
            todayTasks = todayTasks,
            upcomingReminders = upcomingReminders,
            categories = categories,
            statistics = stats,
            filterState = filter,
            isSavingTask = isSaving
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PlantiUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureBuiltInCategories()
        }
    }

    fun refreshTodayDate() {
        _todayEpochDay.value = PlantiCalendarEngine.todayEpochDay()
    }

    // region Biometric App Lock Lifecycle
    fun onAppBackgrounded() {
        viewModelScope.launch {
            val settings = preferences.getSettingsSnapshot()
            if (settings.biometricLockEnabled) {
                preferences.setLastBackgroundEpochMillis(System.currentTimeMillis())
            }
        }
    }

    fun onAppForegrounded() {
        refreshTodayDate()
        viewModelScope.launch {
            val settings = preferences.getSettingsSnapshot()
            if (settings.biometricLockEnabled && settings.lastBackgroundEpochMillis > 0L) {
                val elapsedMillis = System.currentTimeMillis() - settings.lastBackgroundEpochMillis
                val timeoutMillis = settings.autoLockTimeoutMinutes * 60_000L
                if (elapsedMillis >= timeoutMillis) {
                    _isLocked.value = true
                }
            }
        }
    }

    fun unlockApp() {
        _isLocked.value = false
        viewModelScope.launch {
            preferences.setLastBackgroundEpochMillis(0L)
        }
    }
    // endregion

    // region Search, Filter, Sort
    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun updateCategoryFilter(categoryId: Long?) {
        _filterState.update { it.copy(categoryId = categoryId) }
    }

    fun updatePriorityFilter(priority: TaskPriority?) {
        _filterState.update { it.copy(priority = priority) }
    }

    fun updateCompletionFilter(filter: CompletionFilter) {
        _filterState.update { it.copy(completionFilter = filter) }
    }

    fun updateDateScopeFilter(scope: DateFilterScope) {
        _filterState.update { it.copy(dateScope = scope, specificEpochDay = null) }
    }

    fun updateSortOption(sort: TaskSortOption) {
        _filterState.update { it.copy(sortOption = sort) }
    }

    fun resetFilters() {
        _filterState.value = TaskFilterState()
    }
    // endregion

    // region Task CRUD
    fun saveTask(task: TaskEntity, onCompleted: () -> Unit = {}) {
        if (_isSavingTask.value) return
        _isSavingTask.value = true
        viewModelScope.launch {
            try {
                val result = repository.saveTask(task)
                emitReminderFeedbackIfRelevant(result.reminderStatus)
                onCompleted()
            } catch (_: Exception) {
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.error_generic_db))
            } finally {
                _isSavingTask.value = false
            }
        }
    }

    fun toggleTaskCompletion(taskId: Long) {
        viewModelScope.launch {
            try {
                refreshTodayDate()
                val isPersian = uiState.value.settings.language.isPersian
                val result = repository.toggleTaskCompletion(
                    taskId = taskId,
                    useJalaliForRecurrence = isPersian,
                    todayEpochDay = _todayEpochDay.value
                )
                if (result?.generatedNextOccurrence != null) {
                    _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.recurrence_next_scheduled))
                    emitReminderFeedbackIfRelevant(result.nextReminderStatus)
                }
            } catch (_: Exception) {
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.error_generic_db))
            }
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            try {
                repository.deleteTask(taskId)
            } catch (_: Exception) {
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.error_generic_db))
            }
        }
    }

    private fun emitReminderFeedbackIfRelevant(status: ReminderScheduleStatus) {
        val messageRes = when (status) {
            ReminderScheduleStatus.NotRequested -> null
            ReminderScheduleStatus.ScheduledExact -> R.string.reminder_status_exact
            ReminderScheduleStatus.ScheduledInexactFallback -> R.string.reminder_status_inexact
            ReminderScheduleStatus.FailedNoPermission -> R.string.reminder_status_no_permission
            ReminderScheduleStatus.FailedPastTime -> R.string.reminder_status_past
            ReminderScheduleStatus.FailedGloballyDisabled -> R.string.reminder_status_disabled
            is ReminderScheduleStatus.FailedError -> R.string.reminder_status_error
        }
        if (messageRes != null) {
            _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(messageRes))
        }
    }
    // endregion

    // region Categories
    fun createCategory(name: String, colorHex: String, iconKey: String) {
        viewModelScope.launch {
            try {
                repository.createCategory(name, colorHex, iconKey)
            } catch (_: Exception) {
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.error_generic_db))
            }
        }
    }

    fun updateCategory(category: CategoryEntity) {
        viewModelScope.launch {
            try {
                repository.updateCategory(category)
            } catch (_: Exception) {
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.error_generic_db))
            }
        }
    }

    fun deleteCategorySafely(categoryId: Long) {
        viewModelScope.launch {
            try {
                repository.deleteCategorySafely(categoryId)
                if (_filterState.value.categoryId == categoryId) {
                    _filterState.update { it.copy(categoryId = null) }
                }
            } catch (_: Exception) {
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.error_generic_db))
            }
        }
    }
    // endregion

    // region Settings & Onboarding
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferences.setLanguage(language)
            reminderScheduler?.rescheduleAllReminders()
            repository.notifyWidgetsChanged()
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferences.setThemeMode(mode)
        }
    }

    fun setReducedGlassEffects(reduced: Boolean) {
        viewModelScope.launch {
            preferences.setReducedGlassEffects(reduced)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferences.setOnboardingCompleted(true)
        }
    }

    fun setBiometricLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setBiometricLockEnabled(enabled)
            if (!enabled) {
                _isLocked.value = false
                preferences.setLastBackgroundEpochMillis(0L)
            }
        }
    }

    fun setAutoLockTimeoutMinutes(minutes: Int) {
        viewModelScope.launch {
            preferences.setAutoLockTimeoutMinutes(minutes)
        }
    }

    fun setRemindersGloballyEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setRemindersGloballyEnabled(enabled)
            reminderScheduler?.rescheduleAllReminders()
        }
    }

    fun setDefaultPriority(priority: TaskPriority) {
        viewModelScope.launch {
            preferences.setDefaultPriority(priority)
        }
    }

    fun resyncReminders() {
        viewModelScope.launch {
            reminderScheduler?.rescheduleAllReminders()
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            try {
                repository.clearAllUserData()
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.settings_data_cleared))
            } catch (_: Exception) {
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.error_generic_db))
            }
        }
    }
    // endregion

    // region Backup & Restore (SAF)
    fun exportBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val success = withContext(Dispatchers.IO) {
                val categories = repository.getAllCategoriesSnapshot()
                val tasks = repository.getAllTasksSnapshot()
                val settings = preferences.getSettingsSnapshot()
                val json = PlantiBackupManager.serializeToJson(categories, tasks, settings)
                PlantiBackupManager.writeJsonToUri(context, uri, json).isSuccess
            }
            _feedbackEvents.tryEmit(
                UiFeedbackEvent.StringResMessage(
                    if (success) R.string.backup_export_success else R.string.backup_export_failed
                )
            )
        }
    }

    fun inspectBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val parseResult = withContext(Dispatchers.IO) {
                val readResult = PlantiBackupManager.readJsonFromUri(context, uri)
                readResult.fold(
                    onSuccess = { PlantiBackupManager.parseAndValidate(it) },
                    onFailure = { BackupParseResult.Error(BackupErrorReason.IO_FAILURE) }
                )
            }
            when (parseResult) {
                is BackupParseResult.Valid -> {
                    _pendingRestorePayload.value = parseResult.payload
                }
                is BackupParseResult.Error -> {
                    val errorRes = when (parseResult.reason) {
                        BackupErrorReason.EMPTY_FILE -> R.string.backup_error_empty
                        BackupErrorReason.MALFORMED_JSON -> R.string.backup_error_malformed
                        BackupErrorReason.WRONG_APPLICATION -> R.string.backup_error_wrong_app
                        BackupErrorReason.UNSUPPORTED_VERSION -> R.string.backup_error_version
                        BackupErrorReason.INVALID_DATA_SCHEMA -> R.string.backup_error_schema
                        BackupErrorReason.IO_FAILURE -> R.string.backup_error_io
                    }
                    _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(errorRes))
                }
            }
        }
    }

    fun dismissPendingRestore() {
        _pendingRestorePayload.value = null
    }

    fun confirmRestore(replaceExisting: Boolean) {
        val payload = _pendingRestorePayload.value ?: return
        _pendingRestorePayload.value = null
        viewModelScope.launch {
            try {
                repository.restoreData(
                    categories = payload.categories,
                    tasks = payload.tasks,
                    replaceExisting = replaceExisting
                )
                payload.settings?.let { importedSettings ->
                    if (replaceExisting) {
                        preferences.setLanguage(importedSettings.language)
                        preferences.setThemeMode(importedSettings.themeMode)
                        preferences.setReducedGlassEffects(importedSettings.reducedGlassEffects)
                        preferences.setDefaultPriority(importedSettings.defaultPriority)
                        preferences.setAutoLockTimeoutMinutes(importedSettings.autoLockTimeoutMinutes)
                        preferences.setRemindersGloballyEnabled(importedSettings.remindersGloballyEnabled)
                        reminderScheduler?.rescheduleAllReminders()
                        repository.notifyWidgetsChanged()
                    }
                }
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.backup_restore_success))
            } catch (_: Exception) {
                _feedbackEvents.tryEmit(UiFeedbackEvent.StringResMessage(R.string.error_generic_db))
            }
        }
    }
    // endregion

    class Factory(
        private val repository: PlantiRepository,
        private val preferences: PlantiPreferences,
        private val reminderScheduler: PlantiReminderScheduler?
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlantiViewModel(repository, preferences, reminderScheduler) as T
        }
    }
}
