package com.arshiaexplains.planti.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.UserManager
import androidx.work.Configuration
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class BootAndTimeChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val relevant = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"

        if (!relevant) return

        // Avoid accessing credential-encrypted Room/DataStore/WorkManager DB while device is still locked during Direct Boot.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
            if (userManager != null && !userManager.isUserUnlocked) {
                return
            }
        }

        runCatching {
            val appContext = context.applicationContext
            if (!WorkManager.isInitialized()) {
                WorkManager.initialize(appContext, Configuration.Builder().build())
            }
            val workRequest = OneTimeWorkRequestBuilder<PlantiMaintenanceWorker>().build()
            WorkManager.getInstance(appContext).enqueueUniqueWork(
                PlantiMaintenanceWorker.IMMEDIATE_SYNC_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }
}
