package com.arshiaexplains.planti.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.work.Configuration
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.local.PlantiDatabase
import com.arshiaexplains.planti.data.local.entity.AppLanguage
import com.arshiaexplains.planti.data.local.entity.TaskEntity
import com.arshiaexplains.planti.data.preferences.PlantiPreferences
import com.arshiaexplains.planti.data.repository.ReminderScheduleStatus
import com.arshiaexplains.planti.data.repository.ReminderSyncDelegate
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.util.LocaleContextHelper
import java.util.concurrent.TimeUnit

class PlantiReminderScheduler(
    private val context: Context,
    private val database: PlantiDatabase,
    private val preferences: PlantiPreferences,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
    private val exactAlarmScheduleOverride: ((taskId: Long, triggerAtMillis: Long, pendingIntent: PendingIntent) -> Unit)? = null,
    private val fallbackWorkEnqueuer: ((taskId: Long, delayMillis: Long) -> Result<Unit>)? = null,
    private val fallbackWorkCanceller: ((taskId: Long) -> Unit)? = null
) : ReminderSyncDelegate {

    companion object {
        const val CHANNEL_ID = "planti_task_reminders"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val ACTION_FIRE_REMINDER = "com.arshiaexplains.planti.ACTION_FIRE_REMINDER"
        const val ACTION_COMPLETE_TASK = "com.arshiaexplains.planti.ACTION_COMPLETE_TASK"
        const val ACTION_SNOOZE_TASK = "com.arshiaexplains.planti.ACTION_SNOOZE_TASK"
        const val DEFAULT_SNOOZE_MINUTES = 15

        fun fallbackWorkName(taskId: Long): String = "planti_reminder_fallback_$taskId"
    }

    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    private val notificationManager: NotificationManager?
        get() = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    fun ensureNotificationChannel(language: AppLanguage = AppLanguage.ENGLISH) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val localizedContext = LocaleContextHelper.wrapContext(context, language)
            val channel = NotificationChannel(
                CHANNEL_ID,
                localizedContext.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = localizedContext.getString(R.string.notification_channel_desc)
                enableVibration(true)
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canScheduleExactAlarms(): Boolean {
        val manager = alarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun createExactAlarmSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            createNotificationSettingsIntent()
        }
    }

    fun createNotificationSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    override suspend fun syncTaskReminder(task: TaskEntity): ReminderScheduleStatus {
        val settings = preferences.getSettingsSnapshot()
        if (!settings.remindersGloballyEnabled) {
            cancelTaskReminder(task.id)
            return ReminderScheduleStatus.FailedGloballyDisabled
        }
        if (!task.reminderEnabled || task.isCompleted || task.reminderTimeMinutes == null) {
            cancelTaskReminder(task.id)
            return ReminderScheduleStatus.NotRequested
        }
        if (!hasNotificationPermission()) {
            cancelTaskReminder(task.id)
            return ReminderScheduleStatus.FailedNoPermission
        }

        val triggerAtMillis = PlantiCalendarEngine.toEpochMillis(
            epochDay = task.dueEpochDay,
            minutesOfDay = task.reminderTimeMinutes
        )
        if (triggerAtMillis <= nowProvider()) {
            cancelTaskReminder(task.id)
            return ReminderScheduleStatus.FailedPastTime
        }

        return scheduleAtMillis(task.id, triggerAtMillis, settings.language)
    }

    fun scheduleSnooze(
        taskId: Long,
        snoozeMinutes: Int = DEFAULT_SNOOZE_MINUTES,
        language: AppLanguage = AppLanguage.ENGLISH
    ): ReminderScheduleStatus {
        if (!hasNotificationPermission()) {
            return ReminderScheduleStatus.FailedNoPermission
        }
        val triggerAtMillis = nowProvider() + (snoozeMinutes * 60_000L)
        return scheduleAtMillis(taskId, triggerAtMillis, language)
    }

    private fun scheduleAtMillis(
        taskId: Long,
        triggerAtMillis: Long,
        language: AppLanguage
    ): ReminderScheduleStatus {
        ensureNotificationChannel(language)
        val manager = alarmManager
        val pendingIntent = buildReminderPendingIntent(taskId)

        // Primary path: exact AlarmManager trigger when permission is granted.
        if (manager != null && canScheduleExactAlarms()) {
            val exactResult = runCatching {
                if (exactAlarmScheduleOverride != null) {
                    exactAlarmScheduleOverride.invoke(taskId, triggerAtMillis, pendingIntent)
                } else {
                    manager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            }
            if (exactResult.isSuccess) {
                cancelFallbackWork(taskId)
                return ReminderScheduleStatus.ScheduledExact
            }
            // Exact scheduling threw (e.g. SecurityException) — fall back cleanly to WorkManager.
            cancelAlarmPendingIntent(taskId)
            return scheduleWorkManagerFallback(
                taskId = taskId,
                triggerAtMillis = triggerAtMillis,
                priorError = exactResult.exceptionOrNull()?.message
            )
        }

        // Exact alarms denied or AlarmManager unavailable -> cancel any stale alarm and fall back to WorkManager.
        cancelAlarmPendingIntent(taskId)
        return scheduleWorkManagerFallback(
            taskId = taskId,
            triggerAtMillis = triggerAtMillis,
            priorError = if (manager == null) "AlarmManager unavailable" else null
        )
    }

    private fun scheduleWorkManagerFallback(
        taskId: Long,
        triggerAtMillis: Long,
        priorError: String?
    ): ReminderScheduleStatus {
        val delayMillis = (triggerAtMillis - nowProvider()).coerceAtLeast(0L)
        val enqueueResult = if (fallbackWorkEnqueuer != null) {
            fallbackWorkEnqueuer.invoke(taskId, delayMillis)
        } else {
            runCatching {
                val appContext = context.applicationContext
                if (!WorkManager.isInitialized()) {
                    WorkManager.initialize(appContext, Configuration.Builder().build())
                }
                val inputData = Data.Builder()
                    .putLong(EXTRA_TASK_ID, taskId)
                    .build()
                val request = OneTimeWorkRequestBuilder<ReminderFallbackWorker>()
                    .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                    .setInputData(inputData)
                    .build()
                WorkManager.getInstance(appContext).enqueueUniqueWork(
                    fallbackWorkName(taskId),
                    ExistingWorkPolicy.REPLACE,
                    request
                )
                Unit
            }
        }

        return if (enqueueResult.isSuccess) {
            ReminderScheduleStatus.ScheduledInexactFallback
        } else {
            val fallbackError = enqueueResult.exceptionOrNull()?.message
            val detail = listOfNotNull(priorError, fallbackError)
                .filter { it.isNotBlank() }
                .joinToString(" | ")
                .ifBlank { "Reminder scheduling failed" }
            ReminderScheduleStatus.FailedError(detail)
        }
    }

    private fun cancelAlarmPendingIntent(taskId: Long) {
        val manager = alarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE_REMINDER
            putExtra(EXTRA_TASK_ID, taskId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderRequestCode(taskId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null && manager != null) {
            manager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun cancelFallbackWork(taskId: Long) {
        if (fallbackWorkCanceller != null) {
            fallbackWorkCanceller.invoke(taskId)
            return
        }
        runCatching {
            val appContext = context.applicationContext
            if (WorkManager.isInitialized()) {
                WorkManager.getInstance(appContext).cancelUniqueWork(fallbackWorkName(taskId))
            }
        }
    }

    override suspend fun cancelTaskReminder(taskId: Long) {
        cancelAlarmPendingIntent(taskId)
        cancelFallbackWork(taskId)
        notificationManager?.cancel(notificationId(taskId))
    }

    override suspend fun rescheduleAllReminders() {
        val settings = preferences.getSettingsSnapshot()
        ensureNotificationChannel(settings.language)
        val tasks = database.taskDao().getPendingTasksWithReminders()
        if (!settings.remindersGloballyEnabled) {
            tasks.forEach { cancelTaskReminder(it.id) }
            return
        }
        tasks.forEach { syncTaskReminder(it) }
    }

    private fun buildReminderPendingIntent(taskId: Long): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE_REMINDER
            putExtra(EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getBroadcast(
            context,
            reminderRequestCode(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun reminderRequestCode(taskId: Long): Int = (taskId % Int.MAX_VALUE).toInt()
    fun notificationId(taskId: Long): Int = 10_000 + ((taskId % 50_000).toInt())
}
