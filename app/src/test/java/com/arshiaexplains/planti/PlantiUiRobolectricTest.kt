package com.arshiaexplains.planti

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.arshiaexplains.planti.data.local.PlantiDatabase
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.preferences.PlantiPreferences
import com.arshiaexplains.planti.data.repository.PlantiRepository
import com.arshiaexplains.planti.security.BiometricAvailability
import com.arshiaexplains.planti.ui.PlantiApp
import com.arshiaexplains.planti.ui.theme.LiquidGlassTokens
import com.arshiaexplains.planti.ui.viewmodel.PlantiViewModel
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class PlantiUiRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var database: PlantiDatabase
    private lateinit var preferences: PlantiPreferences
    private lateinit var repository: PlantiRepository
    private lateinit var viewModel: PlantiViewModel
    private lateinit var prefsFile: File

    @Before
    fun setup() = runBlocking {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, PlantiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        prefsFile = File(context.cacheDir, "ui_test_prefs_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            produceFile = { prefsFile }
        )
        preferences = PlantiPreferences(dataStore)
        preferences.setOnboardingCompleted(true)
        repository = PlantiRepository(database)
        repository.ensureBuiltInCategories()
        viewModel = PlantiViewModel(repository, preferences, reminderScheduler = null)
        // Wait for initial Eagerly-collected Room + DataStore emission before composing
        val deadline = System.currentTimeMillis() + 5_000
        while (viewModel.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
            Thread.sleep(25)
        }
    }

    @After
    fun teardown() {
        database.close()
        prefsFile.delete()
    }

    private fun launchPlantiApp() {
        composeTestRule.setContent {
            PlantiApp(
                viewModel = viewModel,
                biometricAvailability = BiometricAvailability.AVAILABLE,
                hasNotificationPermission = true,
                canScheduleExactAlarms = true,
                biometricErrorText = null
            )
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `bottom navigation switches across all five destinations`() {
        launchPlantiApp()

        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tasks").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tasks_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_calendar").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calendar_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_statistics").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("statistics_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
    }

    @Test
    fun `language switching, theme switching, and reduced glass toggle update settings and UI`() {
        launchPlantiApp()

        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()

        // Switch language to Persian
        composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lang_fa").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            viewModel.uiState.value.settings.language == AppLanguage.PERSIAN
        }
        composeTestRule.waitForIdle()
        assertEquals(AppLanguage.PERSIAN, viewModel.uiState.value.settings.language)
        composeTestRule.onAllNodesWithText("تنظیمات").onFirst().assertIsDisplayed()

        // Switch theme to Dark
        composeTestRule.onNodeWithTag("settings_theme_dark").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            viewModel.uiState.value.settings.themeMode == AppThemeMode.DARK
        }
        assertEquals(AppThemeMode.DARK, viewModel.uiState.value.settings.themeMode)

        // Toggle Reduced Glass Effects ON in Dark mode
        composeTestRule.onNodeWithTag("settings_screen")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("settings_reduced_glass_switch"))
        composeTestRule.onNodeWithTag("settings_reduced_glass_switch").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            viewModel.uiState.value.settings.reducedGlassEffects
        }
        assertTrue(viewModel.uiState.value.settings.reducedGlassEffects)

        // Toggle Reduced Glass Effects back OFF and restore English + Light
        composeTestRule.onNodeWithTag("settings_reduced_glass_switch").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            !viewModel.uiState.value.settings.reducedGlassEffects
        }
        assertFalse(viewModel.uiState.value.settings.reducedGlassEffects)

        composeTestRule.onNodeWithTag("settings_screen")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("settings_lang_en"))
        composeTestRule.onNodeWithTag("settings_lang_en").performClick()
        composeTestRule.onNodeWithTag("settings_theme_light").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            viewModel.uiState.value.settings.language == AppLanguage.ENGLISH &&
                viewModel.uiState.value.settings.themeMode == AppThemeMode.LIGHT
        }
        assertEquals(AppLanguage.ENGLISH, viewModel.uiState.value.settings.language)
        assertEquals(AppThemeMode.LIGHT, viewModel.uiState.value.settings.themeMode)
    }

    @Test
    fun `creating, editing, completing, and deleting a task updates UI and database`() {
        launchPlantiApp()

        // Open task editor via 3D floating glass FAB
        composeTestRule.onNodeWithTag("fab_add_task").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("task_title_input").performTextInput("Finish Planti release checklist")
        composeTestRule.onNodeWithTag("save_task_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.allTasks.any { it.title == "Finish Planti release checklist" }
        }
        composeTestRule.waitForIdle()

        // Scroll Home LazyColumn down to Today's Tasks, open card to edit title
        val createdTask = viewModel.uiState.value.allTasks.first { it.title == "Finish Planti release checklist" }
        composeTestRule.onNodeWithTag("home_screen")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("task_card_${createdTask.id}"))
        composeTestRule.onNodeWithTag("task_card_${createdTask.id}").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("task_title_input").performTextClearance()
        composeTestRule.onNodeWithTag("task_title_input").performTextInput("Planti QA Verified Task")
        composeTestRule.onNodeWithTag("save_task_button").performScrollTo().performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.allTasks.any { it.id == createdTask.id && it.title == "Planti QA Verified Task" }
        }
        composeTestRule.waitForIdle()

        // Toggle completion on updated task
        composeTestRule.onNodeWithTag("home_screen")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("task_card_${createdTask.id}"))
        composeTestRule.onNodeWithText("Planti QA Verified Task").assertIsDisplayed()

        composeTestRule.onNodeWithTag("task_toggle_${createdTask.id}").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.allTasks.first { it.id == createdTask.id }.isCompleted
        }
        assertTrue(viewModel.uiState.value.allTasks.first { it.id == createdTask.id }.isCompleted)

        // Trigger Liquid Glass delete confirmation dialog and confirm deletion
        composeTestRule.onNodeWithTag("task_delete_${createdTask.id}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Delete").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.allTasks.none { it.id == createdTask.id }
        }
        assertTrue(viewModel.uiState.value.allTasks.none { it.id == createdTask.id })
    }

    @Test
    fun `liquid glass tokens adapt opacity and hardware blur for light, dark, and reduced modes`() {
        val lightFull = LiquidGlassTokens.resolve(isDark = false, reducedGlass = false)
        val lightReduced = LiquidGlassTokens.resolve(isDark = false, reducedGlass = true)
        val darkFull = LiquidGlassTokens.resolve(isDark = true, reducedGlass = false)
        val darkReduced = LiquidGlassTokens.resolve(isDark = true, reducedGlass = true)

        assertTrue(lightFull.supportsHardwareBlur)
        assertFalse(lightReduced.supportsHardwareBlur)
        assertTrue(darkFull.supportsHardwareBlur)
        assertFalse(darkReduced.supportsHardwareBlur)

        assertTrue(lightReduced.surfaceBaseTop.alpha > lightFull.surfaceBaseTop.alpha)
        assertTrue(darkReduced.surfaceBaseTop.alpha > darkFull.surfaceBaseTop.alpha)
        assertFalse(lightFull.isDark)
        assertTrue(darkFull.isDark)
    }

    @Test
    fun `calendar sliding mode switch and bilingual tagline render cleanly in both themes and locales`() {
        launchPlantiApp()

        // Verify Calendar sliding glass segmented switch (Monthly <-> Daily)
        composeTestRule.onNodeWithTag("nav_calendar").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calendar_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("calendar_mode_daily").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calendar_mode_monthly").performClick()
        composeTestRule.waitForIdle()

        // Verify English tagline on Settings About card
        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_screen")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("settings_about_tagline"))
        composeTestRule.onNodeWithText("Plan better. Grow daily.").assertIsDisplayed()

        // Switch to Persian RTL + Dark mode and verify Persian tagline and all 5 tabs render cleanly
        composeTestRule.onNodeWithTag("settings_screen")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("settings_lang_fa"))
        composeTestRule.onNodeWithTag("settings_lang_fa").performClick()
        composeTestRule.onNodeWithTag("settings_theme_dark").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            viewModel.uiState.value.settings.language == AppLanguage.PERSIAN &&
                viewModel.uiState.value.settings.themeMode == AppThemeMode.DARK
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_screen")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("settings_about_tagline"))
        composeTestRule.onNodeWithText("بهتر برنامه‌ریزی کن. هر روز رشد کن.").assertIsDisplayed()

        // Visit all 5 screens in Persian Dark RTL
        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tasks").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tasks_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_calendar").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calendar_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_statistics").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("statistics_screen").assertIsDisplayed()
    }

    @Test
    fun `onboarding renders bilingual tagline and transitions into Home`() {
        runBlocking {
            preferences.setOnboardingCompleted(false)
        }
        val onboardingVm = PlantiViewModel(repository, preferences, reminderScheduler = null)
        val deadline = System.currentTimeMillis() + 5_000
        while (onboardingVm.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
            Thread.sleep(25)
        }

        composeTestRule.setContent {
            PlantiApp(
                viewModel = onboardingVm,
                biometricAvailability = BiometricAvailability.AVAILABLE,
                hasNotificationPermission = true,
                canScheduleExactAlarms = true,
                biometricErrorText = null
            )
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_tagline").assertIsDisplayed()
        composeTestRule.onNodeWithText("Plan better. Grow daily.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            onboardingVm.uiState.value.settings.onboardingCompleted
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
    }
}
