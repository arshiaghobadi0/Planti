package com.arshiaexplains.planti.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.security.BiometricAvailability
import com.arshiaexplains.planti.ui.components.FloatingGlassBottomDock
import com.arshiaexplains.planti.ui.components.FloatingGlassNavigationRail
import com.arshiaexplains.planti.ui.components.GlassNavDestination
import com.arshiaexplains.planti.ui.components.PlantiAmbientGlassBackground
import com.arshiaexplains.planti.ui.screens.BiometricLockScreen
import com.arshiaexplains.planti.ui.screens.CalendarScreen
import com.arshiaexplains.planti.ui.screens.CategoryManagerDialog
import com.arshiaexplains.planti.ui.screens.HomeScreen
import com.arshiaexplains.planti.ui.screens.OnboardingScreen
import com.arshiaexplains.planti.ui.screens.RestoreBackupConfirmDialog
import com.arshiaexplains.planti.ui.screens.SettingsScreen
import com.arshiaexplains.planti.ui.screens.StatisticsScreen
import com.arshiaexplains.planti.ui.screens.TaskEditorSheet
import com.arshiaexplains.planti.ui.screens.TasksScreen
import com.arshiaexplains.planti.ui.theme.LocalLiquidGlassTokens
import com.arshiaexplains.planti.ui.theme.PlantiTheme
import com.arshiaexplains.planti.ui.viewmodel.PlantiViewModel
import com.arshiaexplains.planti.ui.viewmodel.UiFeedbackEvent

object PlantiRoutes {
    const val HOME = "home"
    const val TASKS = "tasks"
    const val CALENDAR = "calendar"
    const val STATISTICS = "statistics"
    const val SETTINGS = "settings"
}

private val mainDestinations = listOf(
    GlassNavDestination(PlantiRoutes.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    GlassNavDestination(PlantiRoutes.TASKS, R.string.nav_tasks, Icons.Rounded.Checklist, Icons.Outlined.Checklist, "nav_tasks"),
    GlassNavDestination(PlantiRoutes.CALENDAR, R.string.nav_calendar, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    GlassNavDestination(PlantiRoutes.STATISTICS, R.string.nav_statistics, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_statistics"),
    GlassNavDestination(PlantiRoutes.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun PlantiApp(
    viewModel: PlantiViewModel,
    biometricAvailability: BiometricAvailability,
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    biometricErrorText: String?,
    externalQuickAddTrigger: Int = 0,
    externalOpenTaskId: Long? = null,
    onConsumeExternalTaskId: () -> Unit = {},
    onTriggerBiometricPrompt: () -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
    onOpenExactAlarmSettings: () -> Unit = {},
    onPermissionRefresh: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
    val pendingRestore by viewModel.pendingRestorePayload.collectAsStateWithLifecycle()

    PlantiTheme(
        themeMode = uiState.settings.themeMode,
        language = uiState.settings.language,
        reducedGlassEffects = uiState.settings.reducedGlassEffects
    ) {
        val localizedContext = LocalContext.current
        val snackbarHostState = remember { SnackbarHostState() }
        val glass = LocalLiquidGlassTokens.current

        LaunchedEffect(viewModel) {
            viewModel.feedbackEvents.collect { event ->
                val message = when (event) {
                    is UiFeedbackEvent.StringResMessage -> localizedContext.getString(event.resId)
                    is UiFeedbackEvent.RawMessage -> event.text
                }
                snackbarHostState.showSnackbar(message)
            }
        }

        PlantiAmbientGlassBackground {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                return@PlantiAmbientGlassBackground
            }

            if (isLocked && uiState.settings.biometricLockEnabled) {
                LaunchedEffect(isLocked, biometricAvailability) {
                    if (biometricAvailability == BiometricAvailability.AVAILABLE) {
                        onTriggerBiometricPrompt()
                    }
                }
                BiometricLockScreen(
                    availability = biometricAvailability,
                    errorText = biometricErrorText,
                    onAuthenticateClick = onTriggerBiometricPrompt,
                    onContinueWhenUnavailable = {
                        viewModel.setBiometricLockEnabled(false)
                        viewModel.unlockApp()
                    }
                )
                return@PlantiAmbientGlassBackground
            }

            if (!uiState.settings.onboardingCompleted) {
                OnboardingScreen(
                    selectedLanguage = uiState.settings.language,
                    selectedTheme = uiState.settings.themeMode,
                    hasNotificationPermission = hasNotificationPermission,
                    canScheduleExactAlarms = canScheduleExactAlarms,
                    onSelectLanguage = viewModel::setLanguage,
                    onSelectTheme = viewModel::setThemeMode,
                    onOpenExactAlarmSettings = onOpenExactAlarmSettings,
                    onPermissionResult = onPermissionRefresh,
                    onFinish = viewModel::completeOnboarding
                )
                return@PlantiAmbientGlassBackground
            }

            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route ?: PlantiRoutes.HOME

            var showTaskEditor by remember { mutableStateOf(false) }
            var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
            var editorInitialEpochDay by remember { mutableLongStateOf(uiState.todayEpochDay) }
            var showCategoryManager by remember { mutableStateOf(false) }

            val navigateToTab: (String) -> Unit = remember(navController) {
                { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }

            // Handle widget Quick-Add deep link
            LaunchedEffect(externalQuickAddTrigger) {
                if (externalQuickAddTrigger > 0) {
                    editingTask = null
                    editorInitialEpochDay = uiState.todayEpochDay
                    showTaskEditor = true
                }
            }

            // Handle notification tap to open specific task
            LaunchedEffect(externalOpenTaskId, uiState.allTasks) {
                if (externalOpenTaskId != null && externalOpenTaskId > 0L) {
                    val target = uiState.allTasks.firstOrNull { it.id == externalOpenTaskId }
                    if (target != null) {
                        editingTask = target
                        editorInitialEpochDay = target.dueEpochDay
                        showTaskEditor = true
                        onConsumeExternalTaskId()
                    }
                }
            }

            // SAF Backup Export / Import Launchers
            val exportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri: Uri? ->
                if (uri != null) {
                    viewModel.exportBackupToUri(localizedContext, uri)
                }
            }

            val importLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                if (uri != null) {
                    viewModel.inspectBackupFromUri(localizedContext, uri)
                }
            }

            val showFab = currentRoute == PlantiRoutes.HOME ||
                currentRoute == PlantiRoutes.TASKS ||
                currentRoute == PlantiRoutes.CALENDAR

            val openNewTaskEditor: () -> Unit = {
                editingTask = null
                editorInitialEpochDay = uiState.todayEpochDay
                showTaskEditor = true
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 840.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(bottom = if (useNavRail) 12.dp else 88.dp, start = 14.dp, end = 14.dp)
                        ) { data ->
                            Snackbar(
                                snackbarData = data,
                                shape = RoundedCornerShape(18.dp),
                                containerColor = glass.surfaceDialogTop,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                actionColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = innerPadding.calculateTopPadding(),
                                    bottom = if (useNavRail) innerPadding.calculateBottomPadding() else 0.dp
                                )
                        ) {
                            if (useNavRail) {
                                FloatingGlassNavigationRail(
                                    destinations = mainDestinations,
                                    currentRoute = currentRoute,
                                    showAddButton = showFab,
                                    onSelectDestination = navigateToTab,
                                    onAddTaskClick = openNewTaskEditor
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                NavHost(
                                    navController = navController,
                                    startDestination = PlantiRoutes.HOME,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 760.dp)
                                ) {
                                    composable(PlantiRoutes.HOME) {
                                        HomeScreen(
                                            state = uiState,
                                            onQuickAddTask = openNewTaskEditor,
                                            onEditTask = { task ->
                                                editingTask = task
                                                editorInitialEpochDay = task.dueEpochDay
                                                showTaskEditor = true
                                            },
                                            onToggleComplete = viewModel::toggleTaskCompletion,
                                            onDeleteTask = viewModel::deleteTask,
                                            onSeeAllTasks = { navigateToTab(PlantiRoutes.TASKS) }
                                        )
                                    }

                                    composable(PlantiRoutes.TASKS) {
                                        TasksScreen(
                                            state = uiState,
                                            onSearchChange = viewModel::updateSearchQuery,
                                            onCategoryFilterChange = viewModel::updateCategoryFilter,
                                            onPriorityFilterChange = viewModel::updatePriorityFilter,
                                            onCompletionFilterChange = viewModel::updateCompletionFilter,
                                            onDateScopeChange = viewModel::updateDateScopeFilter,
                                            onSortChange = viewModel::updateSortOption,
                                            onResetFilters = viewModel::resetFilters,
                                            onAddTask = openNewTaskEditor,
                                            onEditTask = { task ->
                                                editingTask = task
                                                editorInitialEpochDay = task.dueEpochDay
                                                showTaskEditor = true
                                            },
                                            onToggleComplete = viewModel::toggleTaskCompletion,
                                            onDeleteTask = viewModel::deleteTask,
                                            onManageCategories = { showCategoryManager = true }
                                        )
                                    }

                                    composable(PlantiRoutes.CALENDAR) {
                                        CalendarScreen(
                                            state = uiState,
                                            onAddTaskForDate = { pickedDay ->
                                                editingTask = null
                                                editorInitialEpochDay = pickedDay
                                                showTaskEditor = true
                                            },
                                            onEditTask = { task ->
                                                editingTask = task
                                                editorInitialEpochDay = task.dueEpochDay
                                                showTaskEditor = true
                                            },
                                            onToggleComplete = viewModel::toggleTaskCompletion,
                                            onDeleteTask = viewModel::deleteTask
                                        )
                                    }

                                    composable(PlantiRoutes.STATISTICS) {
                                        StatisticsScreen(
                                            state = uiState,
                                            onAddTask = openNewTaskEditor
                                        )
                                    }

                                    composable(PlantiRoutes.SETTINGS) {
                                        SettingsScreen(
                                            state = uiState,
                                            biometricAvailability = biometricAvailability,
                                            hasNotificationPermission = hasNotificationPermission,
                                            canScheduleExactAlarms = canScheduleExactAlarms,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onSelectTheme = viewModel::setThemeMode,
                                            onToggleReducedGlass = viewModel::setReducedGlassEffects,
                                            onToggleBiometricLock = viewModel::setBiometricLockEnabled,
                                            onSelectAutoLockTimeout = viewModel::setAutoLockTimeoutMinutes,
                                            onToggleRemindersGlobal = viewModel::setRemindersGloballyEnabled,
                                            onOpenNotificationSettings = onOpenNotificationSettings,
                                            onOpenExactAlarmSettings = onOpenExactAlarmSettings,
                                            onPermissionRefresh = onPermissionRefresh,
                                            onSelectDefaultPriority = viewModel::setDefaultPriority,
                                            onManageCategories = { showCategoryManager = true },
                                            onExportBackupClick = {
                                                val stamp = PlantiCalendarEngine.formatCompactNumericDate(uiState.todayEpochDay, false)
                                                exportLauncher.launch("planti-backup-$stamp.json")
                                            },
                                            onImportBackupClick = {
                                                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                            },
                                            onDeleteAllData = viewModel::clearAllLocalData
                                        )
                                    }
                                }
                            }
                        }

                        if (!useNavRail) {
                            FloatingGlassBottomDock(
                                destinations = mainDestinations,
                                currentRoute = currentRoute,
                                showAddButton = showFab,
                                onSelectDestination = navigateToTab,
                                onAddTaskClick = openNewTaskEditor,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }

            if (showTaskEditor) {
                TaskEditorSheet(
                    existingTask = editingTask,
                    initialEpochDay = editorInitialEpochDay,
                    defaultPriority = uiState.settings.defaultPriority,
                    categories = uiState.categories,
                    isPersian = uiState.settings.language.isPersian,
                    isSaving = uiState.isSavingTask,
                    onDismiss = { showTaskEditor = false },
                    onSave = { task ->
                        viewModel.saveTask(task) {
                            showTaskEditor = false
                        }
                    },
                    onDelete = editingTask?.let { { id -> viewModel.deleteTask(id) } }
                )
            }

            if (showCategoryManager) {
                CategoryManagerDialog(
                    categories = uiState.categories,
                    onDismiss = { showCategoryManager = false },
                    onCreateCategory = viewModel::createCategory,
                    onUpdateCategory = viewModel::updateCategory,
                    onDeleteCategory = viewModel::deleteCategorySafely
                )
            }

            pendingRestore?.let { payload ->
                RestoreBackupConfirmDialog(
                    payload = payload,
                    isPersian = uiState.settings.language.isPersian,
                    onDismiss = viewModel::dismissPendingRestore,
                    onConfirmRestore = viewModel::confirmRestore
                )
            }
        }
    }
}
