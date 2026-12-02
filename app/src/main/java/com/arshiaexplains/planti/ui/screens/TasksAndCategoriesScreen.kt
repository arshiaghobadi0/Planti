package com.arshiaexplains.planti.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.RecurrenceType
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.domain.logic.CompletionFilter
import com.arshiaexplains.planti.domain.logic.DateFilterScope
import com.arshiaexplains.planti.domain.logic.TaskSortOption
import com.arshiaexplains.planti.ui.components.CategoryIconCatalog
import com.arshiaexplains.planti.ui.components.PlantiColorPalette
import com.arshiaexplains.planti.ui.components.PlantiDatePickerDialog
import com.arshiaexplains.planti.ui.components.PlantiEmptyStateCard
import com.arshiaexplains.planti.ui.components.PlantiTimePickerDialog
import com.arshiaexplains.planti.ui.components.TaskListCard
import com.arshiaexplains.planti.ui.components.resolveDisplayName
import com.arshiaexplains.planti.ui.theme.PlantiTheme
import com.arshiaexplains.planti.ui.theme.parseHexColorOrDefault
import com.arshiaexplains.planti.ui.viewmodel.PlantiUiState

@Composable
fun TasksScreen(
    state: PlantiUiState,
    onSearchChange: (String) -> Unit,
    onCategoryFilterChange: (Long?) -> Unit,
    onPriorityFilterChange: (TaskPriority?) -> Unit,
    onCompletionFilterChange: (CompletionFilter) -> Unit,
    onDateScopeChange: (DateFilterScope) -> Unit,
    onSortChange: (TaskSortOption) -> Unit,
    onResetFilters: () -> Unit,
    onAddTask: () -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onToggleComplete: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onManageCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPersian = state.settings.language.isPersian
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var pendingDeleteTask by remember { mutableStateOf<TaskEntity?>(null) }

    val filter = state.filterState
    val hasActiveFilter = filter.searchQuery.isNotBlank() ||
        filter.categoryId != null ||
        filter.priority != null ||
        filter.completionFilter != CompletionFilter.ALL ||
        filter.dateScope != DateFilterScope.ALL

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("tasks_screen")
    ) {
        // Header + Categories & Sort Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.tasks_title),
                style = MaterialTheme.typography.headlineLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledTonalButton(
                    onClick = onManageCategories,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("manage_categories_button")
                ) {
                    Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.tasks_manage_categories), style = MaterialTheme.typography.labelMedium)
                }

                Box {
                    IconButton(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier.testTag("sort_tasks_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = stringResource(R.string.tasks_sort_label)
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.tasks_sort_due)) },
                            onClick = {
                                onSortChange(TaskSortOption.DUE_DATE)
                                sortMenuExpanded = false
                            },
                            trailingIcon = {
                                if (filter.sortOption == TaskSortOption.DUE_DATE) {
                                    Icon(Icons.Rounded.Check, contentDescription = null)
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.tasks_sort_priority)) },
                            onClick = {
                                onSortChange(TaskSortOption.PRIORITY)
                                sortMenuExpanded = false
                            },
                            trailingIcon = {
                                if (filter.sortOption == TaskSortOption.PRIORITY) {
                                    Icon(Icons.Rounded.Check, contentDescription = null)
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.tasks_sort_created)) },
                            onClick = {
                                onSortChange(TaskSortOption.CREATED_DATE)
                                sortMenuExpanded = false
                            },
                            trailingIcon = {
                                if (filter.sortOption == TaskSortOption.CREATED_DATE) {
                                    Icon(Icons.Rounded.Check, contentDescription = null)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = filter.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(stringResource(R.string.tasks_search_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (filter.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_clear))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("tasks_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Completion & Date Filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filter.completionFilter == CompletionFilter.ALL,
                    onClick = { onCompletionFilterChange(CompletionFilter.ALL) },
                    label = { Text(stringResource(R.string.tasks_filter_all)) }
                )
            }
            item {
                FilterChip(
                    selected = filter.completionFilter == CompletionFilter.PENDING,
                    onClick = { onCompletionFilterChange(CompletionFilter.PENDING) },
                    label = { Text(stringResource(R.string.tasks_filter_pending)) }
                )
            }
            item {
                FilterChip(
                    selected = filter.completionFilter == CompletionFilter.COMPLETED,
                    onClick = { onCompletionFilterChange(CompletionFilter.COMPLETED) },
                    label = { Text(stringResource(R.string.tasks_filter_completed)) }
                )
            }
            item {
                FilterChip(
                    selected = filter.dateScope == DateFilterScope.TODAY,
                    onClick = {
                        onDateScopeChange(
                            if (filter.dateScope == DateFilterScope.TODAY) DateFilterScope.ALL else DateFilterScope.TODAY
                        )
                    },
                    label = { Text(stringResource(R.string.tasks_date_today)) }
                )
            }
            item {
                FilterChip(
                    selected = filter.dateScope == DateFilterScope.UPCOMING,
                    onClick = {
                        onDateScopeChange(
                            if (filter.dateScope == DateFilterScope.UPCOMING) DateFilterScope.ALL else DateFilterScope.UPCOMING
                        )
                    },
                    label = { Text(stringResource(R.string.tasks_date_upcoming)) }
                )
            }
            item {
                FilterChip(
                    selected = filter.dateScope == DateFilterScope.OVERDUE,
                    onClick = {
                        onDateScopeChange(
                            if (filter.dateScope == DateFilterScope.OVERDUE) DateFilterScope.ALL else DateFilterScope.OVERDUE
                        )
                    },
                    label = { Text(stringResource(R.string.tasks_date_overdue)) }
                )
            }
        }

        // Priority & Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf(TaskPriority.HIGH, TaskPriority.MEDIUM, TaskPriority.LOW)) { priority ->
                val pLabel = when (priority) {
                    TaskPriority.HIGH -> stringResource(R.string.priority_high)
                    TaskPriority.MEDIUM -> stringResource(R.string.priority_medium)
                    TaskPriority.LOW -> stringResource(R.string.priority_low)
                }
                FilterChip(
                    selected = filter.priority == priority,
                    onClick = {
                        onPriorityFilterChange(if (filter.priority == priority) null else priority)
                    },
                    label = { Text(pLabel) }
                )
            }
            items(state.categories, key = { "cat_filter_${it.id}" }) { cat ->
                FilterChip(
                    selected = filter.categoryId == cat.id,
                    onClick = {
                        onCategoryFilterChange(if (filter.categoryId == cat.id) null else cat.id)
                    },
                    label = { Text(cat.resolveDisplayName(context)) }
                )
            }
            if (hasActiveFilter) {
                item {
                    TextButton(onClick = onResetFilters) {
                        Icon(Icons.Rounded.FilterListOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_clear))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.filteredTasks.isEmpty()) {
                item {
                    PlantiEmptyStateCard(
                        icon = Icons.Rounded.Search,
                        title = stringResource(R.string.tasks_empty_title),
                        description = stringResource(R.string.tasks_empty_desc),
                        actionLabel = if (hasActiveFilter) stringResource(R.string.action_clear) else stringResource(R.string.action_add_task),
                        onAction = if (hasActiveFilter) onResetFilters else onAddTask
                    )
                }
            } else {
                items(state.filteredTasks, key = { it.id }) { task ->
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
    }

    pendingDeleteTask?.let { taskToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTask = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text(stringResource(R.string.editor_delete_confirm_title)) },
            text = { Text(stringResource(R.string.editor_delete_confirm_body, taskToDelete.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTask(taskToDelete.id)
                        pendingDeleteTask = null
                    },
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    existingTask: TaskEntity?,
    initialEpochDay: Long,
    defaultPriority: TaskPriority,
    categories: List<CategoryEntity>,
    isPersian: Boolean,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(existingTask) { mutableStateOf(existingTask?.title.orEmpty()) }
    var description by remember(existingTask) { mutableStateOf(existingTask?.description.orEmpty()) }
    var notes by remember(existingTask) { mutableStateOf(existingTask?.notes.orEmpty()) }
    var startEpochDay by remember(existingTask, initialEpochDay) {
        mutableLongStateOf(existingTask?.startEpochDay ?: initialEpochDay)
    }
    var dueEpochDay by remember(existingTask, initialEpochDay) {
        mutableLongStateOf(existingTask?.dueEpochDay ?: initialEpochDay)
    }
    var startTimeMinutes by remember(existingTask) { mutableStateOf(existingTask?.startTimeMinutes) }
    var reminderEnabled by remember(existingTask) { mutableStateOf(existingTask?.reminderEnabled ?: false) }
    var reminderTimeMinutes by remember(existingTask) { mutableStateOf(existingTask?.reminderTimeMinutes) }
    var selectedCategoryId by remember(existingTask) {
        mutableLongStateOf(existingTask?.categoryId ?: CategoryEntity.GENERAL_ID)
    }
    var selectedPriority by remember(existingTask, defaultPriority) {
        mutableStateOf(existingTask?.priority ?: defaultPriority)
    }
    var customColorHex by remember(existingTask) { mutableStateOf(existingTask?.customColorHex) }
    var recurrenceType by remember(existingTask) {
        mutableStateOf(existingTask?.recurrenceType ?: RecurrenceType.NONE)
    }
    var repeatEndEpochDay by remember(existingTask) { mutableStateOf(existingTask?.repeatEndEpochDay) }
    var validationErrorRes by remember { mutableStateOf<Int?>(null) }

    // Picker states
    var activeDatePicker by remember { mutableStateOf<String?>(null) } // "start", "due", "repeatEnd"
    var activeTimePicker by remember { mutableStateOf<String?>(null) } // "start", "reminder"
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (existingTask == null) R.string.editor_create_title else R.string.editor_edit_title
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (existingTask != null && onDelete != null) {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_task),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (validationErrorRes != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = stringResource(validationErrorRes!!),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    validationErrorRes = null
                },
                label = { Text(stringResource(R.string.editor_field_title)) },
                placeholder = { Text(stringResource(R.string.editor_field_title_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.editor_field_description)) },
                placeholder = { Text(stringResource(R.string.editor_field_description_placeholder)) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_description_input")
            )

            // Start & Due Dates
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PickerTile(
                    label = stringResource(R.string.editor_field_start_date),
                    value = PlantiCalendarEngine.formatShortDate(startEpochDay, isPersian),
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = { activeDatePicker = "start" },
                    modifier = Modifier.weight(1f)
                )
                PickerTile(
                    label = stringResource(R.string.editor_field_due_date),
                    value = PlantiCalendarEngine.formatShortDate(dueEpochDay, isPersian),
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = { activeDatePicker = "due" },
                    modifier = Modifier.weight(1f)
                )
            }

            // Start Time & Reminder Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PickerTile(
                    label = stringResource(R.string.editor_field_start_time),
                    value = startTimeMinutes?.let { PlantiCalendarEngine.formatTime(it, isPersian) }
                        ?: stringResource(R.string.editor_no_time_set),
                    icon = Icons.Rounded.Schedule,
                    onClick = { activeTimePicker = "start" },
                    onClear = if (startTimeMinutes != null) {
                        { startTimeMinutes = null }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
                PickerTile(
                    label = stringResource(R.string.editor_field_reminder_time),
                    value = reminderTimeMinutes?.let { PlantiCalendarEngine.formatTime(it, isPersian) }
                        ?: stringResource(R.string.editor_no_time_set),
                    icon = Icons.Rounded.Alarm,
                    onClick = { activeTimePicker = "reminder" },
                    onClear = if (reminderTimeMinutes != null) {
                        {
                            reminderTimeMinutes = null
                            reminderEnabled = false
                        }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
            }

            // Reminder Toggle Row
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.editor_field_reminder),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { checked ->
                            reminderEnabled = checked
                            if (checked && reminderTimeMinutes == null) {
                                reminderTimeMinutes = startTimeMinutes ?: (9 * 60)
                            }
                            validationErrorRes = null
                        },
                        modifier = Modifier.testTag("task_reminder_switch")
                    )
                }
            }

            // Priority
            Text(
                text = stringResource(R.string.editor_field_priority),
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    TaskPriority.LOW to R.string.priority_low,
                    TaskPriority.MEDIUM to R.string.priority_medium,
                    TaskPriority.HIGH to R.string.priority_high
                ).forEach { (priority, labelRes) ->
                    FilterChip(
                        selected = selectedPriority == priority,
                        onClick = { selectedPriority = priority },
                        label = { Text(stringResource(labelRes)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Category Selector
            Text(
                text = stringResource(R.string.editor_field_category),
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = cat.id },
                        leadingIcon = {
                            Icon(
                                imageVector = CategoryIconCatalog.iconFor(cat.iconKey),
                                contentDescription = null,
                                tint = parseHexColorOrDefault(cat.colorHex),
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(cat.resolveDisplayName(context)) }
                    )
                }
            }

            // Recurrence
            Text(
                text = stringResource(R.string.editor_field_recurrence),
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    RecurrenceType.NONE to R.string.recurrence_none,
                    RecurrenceType.DAILY to R.string.recurrence_daily,
                    RecurrenceType.WEEKLY to R.string.recurrence_weekly,
                    RecurrenceType.MONTHLY to R.string.recurrence_monthly
                ).forEach { (rec, labelRes) ->
                    FilterChip(
                        selected = recurrenceType == rec,
                        onClick = {
                            recurrenceType = rec
                            if (rec == RecurrenceType.NONE) repeatEndEpochDay = null
                        },
                        leadingIcon = if (rec != RecurrenceType.NONE) {
                            { Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }

            if (recurrenceType != RecurrenceType.NONE) {
                PickerTile(
                    label = stringResource(R.string.editor_field_repeat_end),
                    value = repeatEndEpochDay?.let { PlantiCalendarEngine.formatShortDate(it, isPersian) }
                        ?: stringResource(R.string.editor_no_end_date),
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = { activeDatePicker = "repeatEnd" },
                    onClear = if (repeatEndEpochDay != null) {
                        { repeatEndEpochDay = null }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Custom Accent Color
            Text(
                text = stringResource(R.string.editor_field_color),
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = customColorHex == null,
                    onClick = { customColorHex = null },
                    label = { Text(stringResource(R.string.editor_color_default)) }
                )
                PlantiColorPalette.swatches.forEach { hex ->
                    val swatchColor = parseHexColorOrDefault(hex)
                    val isSelected = customColorHex == hex
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { customColorHex = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.editor_field_notes)) },
                placeholder = { Text(stringResource(R.string.editor_field_notes_placeholder)) },
                minLines = 2,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    enabled = !isSaving,
                    onClick = {
                        val trimmedTitle = title.trim()
                        when {
                            trimmedTitle.isEmpty() -> {
                                validationErrorRes = R.string.editor_error_title_required
                            }
                            dueEpochDay < startEpochDay -> {
                                validationErrorRes = R.string.editor_error_due_before_start
                            }
                            repeatEndEpochDay != null && repeatEndEpochDay!! < dueEpochDay -> {
                                validationErrorRes = R.string.editor_error_repeat_end_before_due
                            }
                            reminderEnabled && reminderTimeMinutes == null -> {
                                validationErrorRes = R.string.editor_error_reminder_time_required
                            }
                            else -> {
                                val entity = (existingTask ?: TaskEntity(
                                    title = trimmedTitle,
                                    startEpochDay = startEpochDay,
                                    dueEpochDay = dueEpochDay
                                )).copy(
                                    title = trimmedTitle,
                                    description = description.trim(),
                                    notes = notes.trim(),
                                    startEpochDay = startEpochDay,
                                    dueEpochDay = dueEpochDay,
                                    startTimeMinutes = startTimeMinutes,
                                    reminderEnabled = reminderEnabled,
                                    reminderTimeMinutes = if (reminderEnabled) reminderTimeMinutes else null,
                                    categoryId = selectedCategoryId,
                                    priority = selectedPriority,
                                    customColorHex = customColorHex,
                                    recurrenceType = recurrenceType,
                                    repeatEndEpochDay = if (recurrenceType == RecurrenceType.NONE) null else repeatEndEpochDay
                                )
                                onSave(entity)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("save_task_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }

    when (activeDatePicker) {
        "start" -> PlantiDatePickerDialog(
            initialEpochDay = startEpochDay,
            isPersian = isPersian,
            onDismiss = { activeDatePicker = null },
            onDateSelected = { picked ->
                startEpochDay = picked
                if (dueEpochDay < picked) dueEpochDay = picked
                activeDatePicker = null
            }
        )
        "due" -> PlantiDatePickerDialog(
            initialEpochDay = dueEpochDay,
            isPersian = isPersian,
            onDismiss = { activeDatePicker = null },
            onDateSelected = { picked ->
                dueEpochDay = picked
                if (startEpochDay > picked) startEpochDay = picked
                activeDatePicker = null
            }
        )
        "repeatEnd" -> PlantiDatePickerDialog(
            initialEpochDay = repeatEndEpochDay ?: (dueEpochDay + 30L),
            isPersian = isPersian,
            onDismiss = { activeDatePicker = null },
            onDateSelected = { picked ->
                repeatEndEpochDay = picked
                activeDatePicker = null
            }
        )
    }

    when (activeTimePicker) {
        "start" -> PlantiTimePickerDialog(
            initialMinutes = startTimeMinutes ?: (9 * 60),
            isPersian = isPersian,
            onDismiss = { activeTimePicker = null },
            onTimeSelected = { mins ->
                startTimeMinutes = mins
                activeTimePicker = null
            }
        )
        "reminder" -> PlantiTimePickerDialog(
            initialMinutes = reminderTimeMinutes ?: startTimeMinutes ?: (9 * 60),
            isPersian = isPersian,
            onDismiss = { activeTimePicker = null },
            onTimeSelected = { mins ->
                reminderTimeMinutes = mins
                reminderEnabled = true
                activeTimePicker = null
            }
        )
    }

    if (showDeleteConfirm && existingTask != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text(stringResource(R.string.editor_delete_confirm_title)) },
            text = { Text(stringResource(R.string.editor_delete_confirm_body, existingTask.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(existingTask.id)
                        showDeleteConfirm = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun PickerTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    onClear: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            if (onClear != null) {
                IconButton(onClick = onClear, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_clear),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryManagerDialog(
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onCreateCategory: (name: String, colorHex: String, iconKey: String) -> Unit,
    onUpdateCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (Long) -> Unit
) {
    val context = LocalContext.current
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCreateForm by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CategoryEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.categories_title))
                IconButton(onClick = {
                    editingCategory = null
                    showCreateForm = true
                }) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.categories_add))
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val catColor = parseHexColorOrDefault(cat.colorHex)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(catColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = CategoryIconCatalog.iconFor(cat.iconKey),
                                    contentDescription = null,
                                    tint = catColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.resolveDisplayName(context),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (cat.isBuiltIn) {
                                    Text(
                                        text = stringResource(R.string.categories_built_in_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = {
                                editingCategory = cat
                                showCreateForm = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                            }
                            if (cat.id != CategoryEntity.GENERAL_ID) {
                                IconButton(onClick = { pendingDelete = cat }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_done))
            }
        }
    )

    if (showCreateForm) {
        CategoryEditDialog(
            existing = editingCategory,
            onDismiss = { showCreateForm = false },
            onSave = { name, hex, iconKey ->
                val target = editingCategory
                if (target == null) {
                    onCreateCategory(name, hex, iconKey)
                } else {
                    onUpdateCategory(
                        target.copy(
                            customName = name,
                            colorHex = hex,
                            iconKey = iconKey
                        )
                    )
                }
                showCreateForm = false
            }
        )
    }

    pendingDelete?.let { cat ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            shape = RoundedCornerShape(26.dp),
            title = { Text(stringResource(R.string.categories_delete_title)) },
            text = {
                Text(stringResource(R.string.categories_delete_body, cat.resolveDisplayName(context)))
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(cat.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryEditDialog(
    existing: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, colorHex: String, iconKey: String) -> Unit
) {
    val context = LocalContext.current
    var name by remember(existing) {
        mutableStateOf(existing?.resolveDisplayName(context).orEmpty())
    }
    var colorHex by remember(existing) {
        mutableStateOf(existing?.colorHex ?: PlantiColorPalette.swatches.first())
    }
    var iconKey by remember(existing) {
        mutableStateOf(existing?.iconKey ?: CategoryIconCatalog.options.first().first)
    }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                stringResource(
                    if (existing == null) R.string.categories_add else R.string.categories_rename
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text(stringResource(R.string.categories_name_label)) },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.categories_error_empty_name)) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider()
                Text(stringResource(R.string.categories_color_label), style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlantiColorPalette.swatches.forEach { hex ->
                        val selected = hex == colorHex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(parseHexColorOrDefault(hex))
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { colorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                Text(stringResource(R.string.categories_icon_label), style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryIconCatalog.options.forEach { (key, icon) ->
                        val selected = key == iconKey
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .clickable { iconKey = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = key,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        showError = true
                    } else {
                        onSave(trimmed, colorHex, iconKey)
                    }
                }
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun TasksScreenPreview() {
    PlantiTheme(themeMode = AppThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
        TasksScreen(
            state = PlantiUiState(
                isLoading = false,
                categories = CategoryEntity.builtInDefaults()
            ),
            onSearchChange = {},
            onCategoryFilterChange = {},
            onPriorityFilterChange = {},
            onCompletionFilterChange = {},
            onDateScopeChange = {},
            onSortChange = {},
            onResetFilters = {},
            onAddTask = {},
            onEditTask = {},
            onToggleComplete = {},
            onDeleteTask = {},
            onManageCategories = {}
        )
    }
}
