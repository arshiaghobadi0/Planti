package com.arshiaexplains.planti

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.arshiaexplains.planti.data.local.PlantiDatabase
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.preferences.PlantiPreferences
import com.arshiaexplains.planti.data.repository.PlantiRepository
import com.arshiaexplains.planti.data.repository.ReminderScheduleStatus
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.reminder.BootAndTimeChangeReceiver
import com.arshiaexplains.planti.reminder.PlantiReminderScheduler
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlantiReminderSchedulerTest {

    private lateinit var app: Application
    private lateinit var database: PlantiDatabase
    private lateinit var preferences: PlantiPreferences
    private lateinit var prefsFile: File

    @Before
    fun setup() {
        app = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(app, PlantiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefsFile = File(app.cacheDir, "reminder_test_prefs_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            produceFile = { prefsFile }
        )
        preferences = PlantiPreferences(dataStore)
    }

    @After
    fun teardown() {
        database.close()
        prefsFile.delete()
    }

    private fun futureTask(id: Long = 42L): Pair<TaskEntity, Long> {
        val futureEpochDay = PlantiCalendarEngine.gregorianToEpochDay(2028, 6, 15)
        val triggerMillis = PlantiCalendarEngine.toEpochMillis(futureEpochDay, 9 * 60 + 30)
        val nowMillis = triggerMillis - 3_600_000L // 1 hour before trigger
        val task = TaskEntity(
            id = id,
            title = "Water plants",
            startEpochDay = futureEpochDay,
            dueEpochDay = futureEpochDay,
            reminderEnabled = true,
            reminderTimeMinutes = 9 * 60 + 30
        )
        return task to nowMillis
    }

    @Test
    fun `exact alarm scheduling succeeds when permissions granted and cancels fallback work`() = runBlocking {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val alarmManager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        ShadowAlarmManager.setCanScheduleExactAlarms(true)

        val (task, nowMillis) = futureTask(10L)
        val cancelledFallbacks = mutableListOf<Long>()
        val enqueuedFallbacks = mutableListOf<Long>()

        val scheduler = PlantiReminderScheduler(
            context = app,
            database = database,
            preferences = preferences,
            nowProvider = { nowMillis },
            fallbackWorkEnqueuer = { taskId, _ ->
                enqueuedFallbacks.add(taskId)
                Result.success(Unit)
            },
            fallbackWorkCanceller = { taskId -> cancelledFallbacks.add(taskId) }
        )

        val status = scheduler.syncTaskReminder(task)
        assertEquals(ReminderScheduleStatus.ScheduledExact, status)
        assertTrue(enqueuedFallbacks.isEmpty())
        assertEquals(listOf(10L), cancelledFallbacks)
        assertTrue(shadowOf(alarmManager).scheduledAlarms.isNotEmpty())
    }

    @Test
    fun `exact alarm denied falls back to WorkManager and reports inexact status`() = runBlocking {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ShadowAlarmManager.setCanScheduleExactAlarms(false)

        val (task, nowMillis) = futureTask(11L)
        val enqueuedFallbacks = mutableListOf<Pair<Long, Long>>()

        val scheduler = PlantiReminderScheduler(
            context = app,
            database = database,
            preferences = preferences,
            nowProvider = { nowMillis },
            fallbackWorkEnqueuer = { taskId, delayMillis ->
                enqueuedFallbacks.add(taskId to delayMillis)
                Result.success(Unit)
            },
            fallbackWorkCanceller = {}
        )

        val status = scheduler.syncTaskReminder(task)
        assertEquals(ReminderScheduleStatus.ScheduledInexactFallback, status)
        assertEquals(1, enqueuedFallbacks.size)
        assertEquals(11L, enqueuedFallbacks.first().first)
        assertEquals(3_600_000L, enqueuedFallbacks.first().second)
    }

    @Test
    fun `AlarmManager SecurityException falls back to WorkManager and reports failure if fallback also fails`() = runBlocking {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)

        val (task, nowMillis) = futureTask(12L)

        // Case 1: AlarmManager throws SecurityException, WorkManager succeeds -> ScheduledInexactFallback
        val fallbackSuccessScheduler = PlantiReminderScheduler(
            context = app,
            database = database,
            preferences = preferences,
            nowProvider = { nowMillis },
            exactAlarmScheduleOverride = { _, _, _ -> throw SecurityException("Exact alarm revoked") },
            fallbackWorkEnqueuer = { _, _ -> Result.success(Unit) },
            fallbackWorkCanceller = {}
        )
        assertEquals(
            ReminderScheduleStatus.ScheduledInexactFallback,
            fallbackSuccessScheduler.syncTaskReminder(task)
        )

        // Case 2: Both AlarmManager and WorkManager fail -> FailedError (never reports success!)
        val bothFailScheduler = PlantiReminderScheduler(
            context = app,
            database = database,
            preferences = preferences,
            nowProvider = { nowMillis },
            exactAlarmScheduleOverride = { _, _, _ -> throw SecurityException("Exact alarm revoked") },
            fallbackWorkEnqueuer = { _, _ -> Result.failure(IllegalStateException("WorkManager unavailable")) },
            fallbackWorkCanceller = {}
        )
        val status = bothFailScheduler.syncTaskReminder(task)
        assertTrue(status is ReminderScheduleStatus.FailedError)
        assertTrue((status as ReminderScheduleStatus.FailedError).message.contains("Exact alarm revoked"))
    }

    @Test
    fun `missing permission past time and global disable return honest failure states`() = runBlocking {
        val (task, nowMillis) = futureTask(13L)
        val scheduler = PlantiReminderScheduler(
            context = app,
            database = database,
            preferences = preferences,
            nowProvider = { nowMillis },
            fallbackWorkEnqueuer = { _, _ -> Result.success(Unit) },
            fallbackWorkCanceller = {}
        )

        // Denied POST_NOTIFICATIONS
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertEquals(ReminderScheduleStatus.FailedNoPermission, scheduler.syncTaskReminder(task))

        // Granted permission, but time is in the past
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val pastScheduler = PlantiReminderScheduler(
            context = app,
            database = database,
            preferences = preferences,
            nowProvider = { nowMillis + 7_200_000L },
            fallbackWorkEnqueuer = { _, _ -> Result.success(Unit) },
            fallbackWorkCanceller = {}
        )
        assertEquals(ReminderScheduleStatus.FailedPastTime, pastScheduler.syncTaskReminder(task))

        // Globally disabled reminders
        preferences.setRemindersGloballyEnabled(false)
        assertEquals(ReminderScheduleStatus.FailedGloballyDisabled, scheduler.syncTaskReminder(task))
    }

    @Test
    fun `completing or deleting a task cancels both alarm and fallback work and channel localizes`() = runBlocking {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ShadowAlarmManager.setCanScheduleExactAlarms(false)

        val cancelledIds = mutableListOf<Long>()
        val (baseTask, nowMillis) = futureTask(0L)
        val scheduler = PlantiReminderScheduler(
            context = app,
            database = database,
            preferences = preferences,
            nowProvider = { nowMillis },
            fallbackWorkEnqueuer = { _, _ -> Result.success(Unit) },
            fallbackWorkCanceller = { cancelledIds.add(it) }
        )
        val repo = PlantiRepository(database, reminderSyncDelegate = scheduler)

        val saved = repo.saveTask(baseTask)
        assertEquals(ReminderScheduleStatus.ScheduledInexactFallback, saved.reminderStatus)

        repo.toggleTaskCompletion(saved.taskId, useJalaliForRecurrence = false)
        assertTrue(cancelledIds.contains(saved.taskId))

        val saved2 = repo.saveTask(baseTask.copy(title = "Delete me"))
        repo.deleteTask(saved2.taskId)
        assertTrue(cancelledIds.contains(saved2.taskId))

        // Verify Persian notification channel localization
        scheduler.ensureNotificationChannel(AppLanguage.PERSIAN)
        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = nm.getNotificationChannel(PlantiReminderScheduler.CHANNEL_ID)
        assertNotNull(channel)
        assertEquals("یادآور کارها", channel.name.toString())

        // Verify BootAndTimeChangeReceiver accepts ACTION_DATE_CHANGED safely without crashing
        BootAndTimeChangeReceiver().onReceive(app, Intent(Intent.ACTION_DATE_CHANGED))
    }
}
