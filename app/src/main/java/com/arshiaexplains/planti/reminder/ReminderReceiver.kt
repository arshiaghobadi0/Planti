package com.arshiaexplains.planti.reminder

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.arshiaexplains.planti.PlantiApplication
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
                        PlantiNotificationPublisher.showTaskReminderNotification(app, taskId)
                    }
                    PlantiReminderScheduler.ACTION_COMPLETE_TASK -> {
                        val settings = app.preferences.getSettingsSnapshot()
                        // Idempotent completion: tapping Complete on a stale notification never un-completes a completed task.
                        app.repository.completeTaskIfPending(
                            taskId = taskId,
                            useJalaliForRecurrence = settings.language.isPersian
                        )
                        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                        nm?.cancel(app.reminderScheduler.notificationId(taskId))
                    }
                    PlantiReminderScheduler.ACTION_SNOOZE_TASK -> {
                        val settings = app.preferences.getSettingsSnapshot()
                        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                        nm?.cancel(app.reminderScheduler.notificationId(taskId))
                        app.reminderScheduler.scheduleSnooze(
                            taskId = taskId,
                            language = settings.language
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
