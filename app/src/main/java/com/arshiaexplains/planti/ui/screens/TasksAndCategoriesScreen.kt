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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.Sort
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.arshiaexplains.planti.ui.components.ApplyNativeWindowBlur
import com.arshiaexplains.planti.ui.components.CategoryIconCatalog
import com.arshiaexplains.planti.ui.components.LiquidGlassDialog
import com.arshiaexplains.planti.ui.components.LiquidGlassDivider
import com.arshiaexplains.planti.ui.components.LiquidGlassInteractiveCard
import com.arshiaexplains.planti.ui.components.LiquidGlassSurface
import com.arshiaexplains.planti.ui.components.PlantiAmbientGlassBackground
import com.arshiaexplains.planti.ui.components.PlantiColorPalette
import com.arshiaexplains.planti.ui.components.PlantiDatePickerDialog
import com.arshiaexplains.planti.ui.components.PlantiEmptyStateCard
import com.arshiaexplains.planti.ui.components.PlantiTimePickerDialog
import com.arshiaexplains.planti.ui.components.TaskListCard
import com.arshiaexplains.planti.ui.components.liquidGlassFilterChipBorder
import com.arshiaexplains.planti.ui.components.liquidGlassFilterChipColors
import com.arshiaexplains.planti.ui.components.liquidGlassTextFieldColors
import com.arshiaexplains.planti.ui.components.resolveDisplayName
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens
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
    val glass = LocalLiquidGlassTokens.current
    val isPersian = state.settings.language.isPersian
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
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
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledTonalButton(
                    onClick = onManageCategories,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = glass.surfaceChipUnselected,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, glass.borderMid),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("manage_categories_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Category,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.tasks_manage_categories), style = MaterialTheme.typography.labelMedium)
                }

                Box {
                    IconButton(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(glass.surfaceChipUnselected)
                            .border(1.dp, glass.borderMid, CircleShape)
                            .testTag("sort_tasks_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = stringResource(R.string.tasks_sort_label),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false },
                        containerColor = glass.surfaceDialogTop,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, glass.borderMid)
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.tasks_sort_due)) },
                            onClick = {
                                onSortChange(TaskSortOption.DUE_DATE)
                                sortMenuExpanded = false
                            },
                            trailingIcon = {
                                if (filter.sortOption == TaskSortOption.DUE_DATE) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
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
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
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
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Translucent Liquid Glass Search Field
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
            shape = RoundedCornerShape(20.dp),
            colors = liquidGlassTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("tasks_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Completion & Date Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val sel = filter.completionFilter == CompletionFilter.ALL
                FilterChip(
                    selected = sel,
                    onClick = { onCompletionFilterChange(CompletionFilter.ALL) },
                    label = { Text(stringResource(R.string.tasks_filter_all)) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(sel)
                )
            }
            item {
                val sel = filter.completionFilter == CompletionFilter.PENDING
                FilterChip(
                    selected = sel,
                    onClick = { onCompletionFilterChange(CompletionFilter.PENDING) },
                    label = { Text(stringResource(R.string.tasks_filter_pending)) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(sel)
                )
            }
            item {
                val sel = filter.completionFilter == CompletionFilter.COMPLETED
                FilterChip(
                    selected = sel,
                    onClick = { onCompletionFilterChange(CompletionFilter.COMPLETED) },
                    label = { Text(stringResource(R.string.tasks_filter_completed)) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(sel)
                )
            }
            item {
                val sel = filter.dateScope == DateFilterScope.TODAY
                FilterChip(
                    selected = sel,
                    onClick = {
                        onDateScopeChange(
                            if (sel) DateFilterScope.ALL else DateFilterScope.TODAY
                        )
                    },
                    label = { Text(stringResource(R.string.tasks_date_today)) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(sel)
                )
            }
            item {
                val sel = filter.dateScope == DateFilterScope.UPCOMING
                FilterChip(
                    selected = sel,
                    onClick = {
                        onDateScopeChange(
                            if (sel) DateFilterScope.ALL else DateFilterScope.UPCOMING
                        )
                    },
                    label = { Text(stringResource(R.string.tasks_date_upcoming)) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(sel)
                )
            }
            item {
                val sel = filter.dateScope == DateFilterScope.OVERDUE
                FilterChip(
                    selected = sel,
                    onClick = {
                        onDateScopeChange(
                            if (sel) DateFilterScope.ALL else DateFilterScope.OVERDUE
                        )
                    },
                    label = { Text(stringResource(R.string.tasks_date_overdue)) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(sel)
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
                val sel = filter.priority == priority
                FilterChip(
                    selected = sel,
                    onClick = { onPriorityFilterChange(if (sel) null else priority) },
                    label = { Text(pLabel) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(sel)
                )
            }
            items(state.categories, key = { "cat_filter_${it.id}" }) { cat ->
                val sel = filter.categoryId == cat.id
                FilterChip(
                    selected = sel,
                    onClick = { onCategoryFilterChange(if (sel) null else cat.id) },
                    label = { Text(cat.resolveDisplayName(context)) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(sel)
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
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 6.dp,
                bottom = 112.dp + navBottom
            ),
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
        LiquidGlassDialog(
            onDismissRequest = { pendingDeleteTask = null },
            title = { Text(stringResource(R.string.editor_delete_confirm_title)) },
            text = { Text(stringResource(R.string.editor_delete_confirm_body, taskToDelete.title)) },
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
    val glass = LocalLiquidGlassTokens.current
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

    var activeDatePicker by remember { mutableStateOf<String?>(null) }
    var activeTimePicker by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = glass.surfaceSheetTop,
        scrimColor = glass.modalScrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(44.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(glass.borderTopStart.copy(alpha = if (glass.isDark) 0.35f else 0.75f))
            )
        }
    ) {
        ApplyNativeWindowBlur(blurRadiusPx = 30)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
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
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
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
                LiquidGlassSurface(
                    shape = RoundedCornerShape(16.dp),
                    accentBorderColor = MaterialTheme.colorScheme.error,
                    tintOverlay = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    shadowElevation = 2.dp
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
                shape = RoundedCornerShape(18.dp),
                colors = liquidGlassTextFieldColors(),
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
                shape = RoundedCornerShape(18.dp),
                colors = liquidGlassTextFieldColors(),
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
            LiquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 3.dp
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
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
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
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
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
                    val sel = selectedPriority == priority
                    FilterChip(
                        selected = sel,
                        onClick = { selectedPriority = priority },
                        label = { Text(stringResource(labelRes)) },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(sel),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Category Selector
            Text(
                text = stringResource(R.string.editor_field_category),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val sel = selectedCategoryId == cat.id
                    FilterChip(
                        selected = sel,
                        onClick = { selectedCategoryId = cat.id },
                        leadingIcon = {
                            Icon(
                                imageVector = CategoryIconCatalog.iconFor(cat.iconKey),
                                contentDescription = null,
                                tint = parseHexColorOrDefault(cat.colorHex),
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(cat.resolveDisplayName(context)) },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(sel)
                    )
                }
            }

            // Recurrence
            Text(
                text = stringResource(R.string.editor_field_recurrence),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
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
                    val sel = recurrenceType == rec
                    FilterChip(
                        selected = sel,
                        onClick = {
                            recurrenceType = rec
                            if (rec == RecurrenceType.NONE) repeatEndEpochDay = null
                        },
                        leadingIcon = if (rec != RecurrenceType.NONE) {
                            { Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text(stringResource(labelRes)) },
                        colors = liquidGlassFilterChipColors(),
                        border = liquidGlassFilterChipBorder(sel)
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
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val defaultSel = customColorHex == null
                FilterChip(
                    selected = defaultSel,
                    onClick = { customColorHex = null },
                    label = { Text(stringResource(R.string.editor_color_default)) },
                    colors = liquidGlassFilterChipColors(),
                    border = liquidGlassFilterChipBorder(defaultSel)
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
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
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
                shape = RoundedCornerShape(18.dp),
                colors = liquidGlassTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, glass.borderMid),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = glass.surfaceChipUnselected
                    ),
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
        LiquidGlassDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.editor_delete_confirm_title)) },
            text = { Text(stringResource(R.string.editor_delete_confirm_body, existingTask.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(existingTask.id)
                        showDeleteConfirm = false
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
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
    icon: ImageVector,
    onClick: () -> Unit,
    onClear: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    LiquidGlassInteractiveCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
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
                    color = MaterialTheme.colorScheme.onSurface,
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
    val glass = LocalLiquidGlassTokens.current
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCreateForm by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CategoryEntity?>(null) }

    LiquidGlassDialog(
        onDismissRequest = onDismiss,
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
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.categories_add),
                        tint = MaterialTheme.colorScheme.primary
                    )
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
                    val rowShape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(glass.surfaceSubtle)
                            .border(0.9.dp, glass.borderMid, rowShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(catColor.copy(alpha = 0.20f))
                                .border(0.8.dp, catColor.copy(alpha = 0.4f), CircleShape),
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
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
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
        LiquidGlassDialog(
            onDismissRequest = { pendingDelete = null },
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
                    shape = RoundedCornerShape(14.dp),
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
    val glass = LocalLiquidGlassTokens.current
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

    LiquidGlassDialog(
        onDismissRequest = onDismiss,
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
                    shape = RoundedCornerShape(16.dp),
                    colors = liquidGlassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                LiquidGlassDivider()
                Text(
                    text = stringResource(R.string.categories_color_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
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
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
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
                Text(
                    text = stringResource(R.string.categories_icon_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryIconCatalog.options.forEach { (key, icon) ->
                        val selected = key == iconKey
                        val iconShape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(iconShape)
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.28f else 0.18f)
                                    } else {
                                        glass.surfaceSubtle
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else glass.borderMid,
                                    shape = iconShape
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
                },
                shape = RoundedCornerShape(14.dp)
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
        PlantiAmbientGlassBackground {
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
}
