package com.arshiaexplains.planti

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.arshiaexplains.planti.backup.BackupErrorReason
import com.arshiaexplains.planti.backup.BackupParseResult
import com.arshiaexplains.planti.backup.PlantiBackupManager
import com.arshiaexplains.planti.data.local.PlantiDatabase
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.AppThemeMode
import com.arshiaexplains.planti.data.local.entity.CategoryEntity
import com.arshiaexplains.planti.data.local.entity.RecurrenceType
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.local.entity.TaskPriority
import com.arshiaexplains.planti.data.preferences.PlantiPreferences
import com.arshiaexplains.planti.data.preferences.UserSettings
import com.arshiaexplains.planti.data.repository.PlantiRepository
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlantiPersistenceAndBackupTest {

    private lateinit var context: Context
    private lateinit var database: PlantiDatabase
    private lateinit var repository: PlantiRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, PlantiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = PlantiRepository(database)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `task CRUD recurring completion deduplication and idempotent complete work properly in Room`() = runBlocking {
        val today = PlantiCalendarEngine.gregorianToEpochDay(2026, 6, 1)
        val saveResult = repository.saveTask(
            TaskEntity(
                title = "Read 20 pages",
                description = "Technical book",
                notes = "Chapter 4",
                startEpochDay = today + 3, // intentionally > dueEpochDay to test normalization
                dueEpochDay = today,
                priority = TaskPriority.HIGH,
                customColorHex = "#3A86FF",
                recurrenceType = RecurrenceType.DAILY
            )
        )
        assertTrue(saveResult.taskId > 0L)

        // Verify date normalization & update
        val fetched = repository.getTaskById(saveResult.taskId)!!
        assertEquals(today, fetched.startEpochDay)
        assertEquals("Chapter 4", fetched.notes)
        repository.saveTask(fetched.copy(title = "Read 30 pages"))
        assertEquals("Read 30 pages", repository.getTaskById(saveResult.taskId)!!.title)

        // Complete recurring task -> logs completed instance and creates next day's instance
        val toggle = repository.toggleTaskCompletion(
            taskId = saveResult.taskId,
            useJalaliForRecurrence = false,
            todayEpochDay = today
        )
        assertNotNull(toggle)
        assertTrue(toggle!!.updatedTask.isCompleted)
        assertNotNull(toggle.generatedNextOccurrence)
        assertEquals(today + 1L, toggle.generatedNextOccurrence!!.dueEpochDay)
        assertEquals(2, repository.getAllTasksSnapshot().size)

        // Un-complete and re-complete -> must NOT create a duplicate next occurrence
        repository.toggleTaskCompletion(saveResult.taskId, useJalaliForRecurrence = false, todayEpochDay = today)
        val reComplete = repository.toggleTaskCompletion(saveResult.taskId, useJalaliForRecurrence = false, todayEpochDay = today)
        assertNull(reComplete!!.generatedNextOccurrence)
        assertEquals(2, repository.getAllTasksSnapshot().size)

        // Idempotent notification completion: calling completeTaskIfPending on an already-completed task does NOT un-complete it
        val staleClick = repository.completeTaskIfPending(saveResult.taskId, useJalaliForRecurrence = false, todayEpochDay = today)
        assertNull(staleClick)
        assertTrue(repository.getTaskById(saveResult.taskId)!!.isCompleted)

        // Delete
        repository.deleteTask(saveResult.taskId)
        assertEquals(1, repository.getAllTasksSnapshot().size)
    }

    @Test
    fun `deleting a category reassigns tasks to General instead of deleting tasks`() = runBlocking {
        val today = PlantiCalendarEngine.gregorianToEpochDay(2026, 6, 1)
        val customCatId = repository.createCategory("Side Project", "#9B6BFF", "code")
        val saved = repository.saveTask(
            TaskEntity(
                title = "Ship Planti v1",
                startEpochDay = today,
                dueEpochDay = today,
                categoryId = customCatId
            )
        )

        val deleted = repository.deleteCategorySafely(customCatId)
        assertTrue(deleted)

        val remainingTask = repository.getTaskById(saved.taskId)
        assertNotNull(remainingTask)
        assertEquals(CategoryEntity.GENERAL_ID, remainingTask!!.categoryId)
    }

    @Test
    fun `backup preserves reducedGlassEffects supports v1 compatibility and rejects invalid schemas`() = runBlocking {
        val today = PlantiCalendarEngine.gregorianToEpochDay(2026, 6, 1)
        repository.ensureBuiltInCategories()
        val catId = repository.createCategory("Travel", "#00A3A3", "star")
        repository.saveTask(
            TaskEntity(
                title = "Pack passport",
                description = "Check expiry",
                notes = "Keep in front pocket",
                startEpochDay = today,
                dueEpochDay = today,
                categoryId = catId,
                priority = TaskPriority.HIGH
            )
        )

        val json = PlantiBackupManager.serializeToJson(
            categories = repository.getAllCategoriesSnapshot(),
            tasks = repository.getAllTasksSnapshot(),
            settings = UserSettings(
                language = AppLanguage.PERSIAN,
                themeMode = AppThemeMode.DARK,
                reducedGlassEffects = true,
                defaultPriority = TaskPriority.HIGH
            )
        )

        val parsed = PlantiBackupManager.parseAndValidate(json)
        assertTrue(parsed is BackupParseResult.Valid)
        val validPayload = (parsed as BackupParseResult.Valid).payload
        assertEquals(1, validPayload.tasks.size)
        assertEquals("Pack passport", validPayload.tasks.first().title)
        val restoredSettings = validPayload.settings!!
        assertTrue(restoredSettings.reducedGlassEffects)
        assertEquals(AppLanguage.PERSIAN, restoredSettings.language)
        assertEquals(AppThemeMode.DARK, restoredSettings.themeMode)

        // Legacy v1 JSON without reducedGlassEffects field stays valid and defaults to false
        val legacyJson = """
            {
              "appId":"com.arshiaexplains.planti",
              "formatVersion":1,
              "settings":{"language":"en","themeMode":"LIGHT","defaultPriority":"MEDIUM","autoLockTimeoutMinutes":1,"remindersGloballyEnabled":true},
              "categories":[],
              "tasks":[]
            }
        """.trimIndent()
        val legacyParsed = PlantiBackupManager.parseAndValidate(legacyJson)
        assertTrue(legacyParsed is BackupParseResult.Valid)
        assertFalse((legacyParsed as BackupParseResult.Valid).payload.settings!!.reducedGlassEffects)

        // Add another local task then test Merge mode
        repository.saveTask(
            TaskEntity(title = "Local only task", startEpochDay = today, dueEpochDay = today)
        )
        repository.restoreData(validPayload.categories, validPayload.tasks, replaceExisting = false)
        assertEquals(2, repository.getAllTasksSnapshot().size)

        // Test Replace mode
        repository.restoreData(validPayload.categories, validPayload.tasks, replaceExisting = true)
        val afterReplace = repository.getAllTasksSnapshot()
        assertEquals(1, afterReplace.size)
        assertEquals("Pack passport", afterReplace.first().title)

        // Error cases
        assertEquals(
            BackupErrorReason.EMPTY_FILE,
            (PlantiBackupManager.parseAndValidate("   ") as BackupParseResult.Error).reason
        )
        assertEquals(
            BackupErrorReason.MALFORMED_JSON,
            (PlantiBackupManager.parseAndValidate("{broken json") as BackupParseResult.Error).reason
        )
        assertEquals(
            BackupErrorReason.WRONG_APPLICATION,
            (PlantiBackupManager.parseAndValidate("""{"appId":"other.app","formatVersion":1}""") as BackupParseResult.Error).reason
        )
        assertEquals(
            BackupErrorReason.UNSUPPORTED_VERSION,
            (PlantiBackupManager.parseAndValidate("""{"appId":"com.arshiaexplains.planti","formatVersion":99,"categories":[],"tasks":[]}""") as BackupParseResult.Error).reason
        )
        assertEquals(
            BackupErrorReason.INVALID_DATA_SCHEMA,
            (PlantiBackupManager.parseAndValidate(
                """{"appId":"com.arshiaexplains.planti","formatVersion":1,"categories":[],"tasks":[{"title":"Bad","startEpochDay":"not_a_num","dueEpochDay":10}]}"""
            ) as BackupParseResult.Error).reason
        )
        assertEquals(
            BackupErrorReason.INVALID_DATA_SCHEMA,
            (PlantiBackupManager.parseAndValidate(
                """{"appId":"com.arshiaexplains.planti","formatVersion":1,"categories":[],"tasks":[{"title":"Bad","startEpochDay":20,"dueEpochDay":20,"repeatEndEpochDay":10}]}"""
            ) as BackupParseResult.Error).reason
        )
    }

    @Test
    fun `DataStore preferences persist language theme biometric reducedGlass and default priority`() {
        runBlocking {
            val tempFile = File(context.cacheDir, "test_prefs_${System.nanoTime()}.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(
                scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
                produceFile = { tempFile }
            )
            val prefs = PlantiPreferences(dataStore)

            prefs.setLanguage(AppLanguage.PERSIAN)
            prefs.setThemeMode(AppThemeMode.DARK)
            prefs.setReducedGlassEffects(true)
            prefs.setOnboardingCompleted(true)
            prefs.setBiometricLockEnabled(true)
            prefs.setAutoLockTimeoutMinutes(5)
            prefs.setDefaultPriority(TaskPriority.HIGH)

            val snapshot = prefs.getSettingsSnapshot()
            assertEquals(AppLanguage.PERSIAN, snapshot.language)
            assertEquals(AppThemeMode.DARK, snapshot.themeMode)
            assertTrue(snapshot.reducedGlassEffects)
            assertTrue(snapshot.onboardingCompleted)
            assertTrue(snapshot.biometricLockEnabled)
            assertEquals(5, snapshot.autoLockTimeoutMinutes)
            assertEquals(TaskPriority.HIGH, snapshot.defaultPriority)

            tempFile.delete()
        }
    }
}
