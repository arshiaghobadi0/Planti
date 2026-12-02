package com.arshiaexplains.planti.reminder

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.arshiaexplains.planti.MainActivity
import com.arshiaexplains.planti.PlantiApplication
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.util.LocaleContextHelper

/**
 * Shared notification renderer used by both exact AlarmManager triggers ([ReminderReceiver])
 * and WorkManager fallback triggers ([ReminderFallbackWorker]) so every reminder presents
 * identical localized content, Complete action, and Snooze action.
 */
object PlantiNotificationPublisher {

    suspend fun showTaskReminderNotification(app: PlantiApplication, taskId: Long): Boolean {
        val settings = app.preferences.getSettingsSnapshot()
        if (!settings.remindersGloballyEnabled) return false
        if (!app.reminderScheduler.hasNotificationPermission()) return false

        val task = app.repository.getTaskById(taskId) ?: return false
        if (task.isCompleted || !task.reminderEnabled) return false

        val localizedContext = LocaleContextHelper.wrapContext(app, settings.language)
        app.reminderScheduler.ensureNotificationChannel(settings.language)

        val openIntent = Intent(app, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_TASK_ID, task.id)
        }
        val openPendingIntent = PendingIntent.getActivity(
            app,
            app.reminderScheduler.reminderRequestCode(task.id),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val completeIntent = Intent(app, ReminderReceiver::class.java).apply {
            action = PlantiReminderScheduler.ACTION_COMPLETE_TASK
            putExtra(PlantiReminderScheduler.EXTRA_TASK_ID, task.id)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            app,
            app.reminderScheduler.reminderRequestCode(task.id) + 100_000,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(app, ReminderReceiver::class.java).apply {
            action = PlantiReminderScheduler.ACTION_SNOOZE_TASK
            putExtra(PlantiReminderScheduler.EXTRA_TASK_ID, task.id)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            app,
            app.reminderScheduler.reminderRequestCode(task.id) + 200_000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val contentText = task.description.ifBlank {
            localizedContext.getString(R.string.notification_default_body)
        }

        val notification = NotificationCompat.Builder(app, PlantiReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_planti)
            .setColor(ContextCompat.getColor(app, R.color.planti_primary))
            .setContentTitle(task.title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(
                0,
                localizedContext.getString(R.string.notification_action_complete),
                completePendingIntent
            )
            .addAction(
                0,
                localizedContext.getString(R.string.notification_action_snooze),
                snoozePendingIntent
            )
            .build()

        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        nm.notify(app.reminderScheduler.notificationId(task.id), notification)
        return true
    }
}

/**
 * WorkManager fallback worker scheduled when exact alarm access is unavailable or AlarmManager fails.
 */
class ReminderFallbackWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(PlantiReminderScheduler.EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) return Result.success()

        val app = applicationContext as? PlantiApplication ?: return Result.success()
        return runCatching {
            PlantiNotificationPublisher.showTaskReminderNotification(app, taskId)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}
