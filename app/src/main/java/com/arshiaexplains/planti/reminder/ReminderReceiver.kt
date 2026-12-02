package com.arshiaexplains.planti.reminder

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.arshiaexplains.planti.MainActivity
import com.arshiaexplains.planti.PlantiApplication
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.util.LocaleContextHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(PlantiReminderScheduler.EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) return

        val app = context.applicationContext as? PlantiApplication ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    PlantiReminderScheduler.ACTION_FIRE_REMINDER -> {
                        handleFireReminder(app, taskId)
                    }
                    PlantiReminderScheduler.ACTION_COMPLETE_TASK -> {
                        val settings = app.preferences.getSettingsSnapshot()
                        app.repository.toggleTaskCompletion(
                            taskId = taskId,
                            useJalaliForRecurrence = settings.language.isPersian
                        )
                        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                        nm?.cancel(app.reminderScheduler.notificationId(taskId))
                    }
                    PlantiReminderScheduler.ACTION_SNOOZE_TASK -> {
                        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                        nm?.cancel(app.reminderScheduler.notificationId(taskId))
                        app.reminderScheduler.scheduleSnooze(taskId)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleFireReminder(app: PlantiApplication, taskId: Long) {
        val settings = app.preferences.getSettingsSnapshot()
        if (!settings.remindersGloballyEnabled) return
        if (!app.reminderScheduler.hasNotificationPermission()) return

        val task = app.repository.getTaskById(taskId) ?: return
        if (task.isCompleted || !task.reminderEnabled) return

        val localizedContext = LocaleContextHelper.wrapContext(app, settings.language)
        app.reminderScheduler.ensureNotificationChannel()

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
        nm?.notify(app.reminderScheduler.notificationId(task.id), notification)
    }
}
