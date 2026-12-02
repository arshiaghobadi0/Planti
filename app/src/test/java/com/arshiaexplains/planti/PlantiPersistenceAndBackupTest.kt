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
    fun `task CRUD and recurring completion persist properly in Room`() = runBlocking {
        val today = PlantiCalendarEngine.gregorianToEpochDay(2026, 6, 1)
        val saveResult = repository.saveTask(
            TaskEntity(
                title = "Read 20 pages",
                description = "Technical book",
                startEpochDay = today,
                dueEpochDay = today,
                priority = TaskPriority.HIGH,
                recurrenceType = RecurrenceType.DAILY
            )
        )
        assertTrue(saveResult.taskId > 0L)

        // Update
        val fetched = repository.getTaskById(saveResult.taskId)!!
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
    fun `backup serialization validation merge replace and corruption handling work safely`() = runBlocking {
        val today = PlantiCalendarEngine.gregorianToEpochDay(2026, 6, 1)
        repository.ensureBuiltInCategories()
        val catId = repository.createCategory("Travel", "#00A3A3", "star")
        repository.saveTask(
            TaskEntity(
                title = "Pack passport",
                startEpochDay = today,
                dueEpochDay = today,
                categoryId = catId,
                priority = TaskPriority.HIGH
            )
        )

        val json = PlantiBackupManager.serializeToJson(
            categories = repository.getAllCategoriesSnapshot(),
            tasks = repository.getAllTasksSnapshot(),
            settings = UserSettings(language = AppLanguage.PERSIAN, themeMode = AppThemeMode.DARK)
        )

        val parsed = PlantiBackupManager.parseAndValidate(json)
        assertTrue(parsed is BackupParseResult.Valid)
        val validPayload = (parsed as BackupParseResult.Valid).payload
        assertEquals(1, validPayload.tasks.size)
        assertEquals("Pack passport", validPayload.tasks.first().title)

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
    }

    @Test
    fun `DataStore preferences persist language theme biometric and default priority`() {
        runBlocking {
            val tempFile = File(context.cacheDir, "test_prefs_${System.nanoTime()}.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(
                scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
                produceFile = { tempFile }
            )
            val prefs = PlantiPreferences(dataStore)

            prefs.setLanguage(AppLanguage.PERSIAN)
            prefs.setThemeMode(AppThemeMode.DARK)
            prefs.setOnboardingCompleted(true)
            prefs.setBiometricLockEnabled(true)
            prefs.setAutoLockTimeoutMinutes(5)
            prefs.setDefaultPriority(TaskPriority.HIGH)

            val snapshot = prefs.getSettingsSnapshot()
            assertEquals(AppLanguage.PERSIAN, snapshot.language)
            assertEquals(AppThemeMode.DARK, snapshot.themeMode)
            assertTrue(snapshot.onboardingCompleted)
            assertTrue(snapshot.biometricLockEnabled)
            assertEquals(5, snapshot.autoLockTimeoutMinutes)
            assertEquals(TaskPriority.HIGH, snapshot.defaultPriority)

            tempFile.delete()
        }
    }
}
