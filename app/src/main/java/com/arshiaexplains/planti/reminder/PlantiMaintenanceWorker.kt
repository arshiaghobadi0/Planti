package com.arshiaexplains.planti.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.arshiaexplains.planti.PlantiApplication
import com.arshiaexplains.planti.widget.PlantiWidgetProvider
import java.util.concurrent.TimeUnit

class PlantiMaintenanceWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? PlantiApplication ?: return Result.success()
        return try {
            app.reminderScheduler.rescheduleAllReminders()
            PlantiWidgetProvider.updateAllWidgets(applicationContext)
            Result.success()
        } catch (ex: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val PERIODIC_WORK_NAME = "planti_periodic_maintenance"
        const val IMMEDIATE_SYNC_WORK_NAME = "planti_immediate_resync"

        fun schedulePeriodicMaintenance(context: Context) {
            runCatching {
                val appContext = context.applicationContext
                if (!WorkManager.isInitialized()) {
                    WorkManager.initialize(
                        appContext,
                        androidx.work.Configuration.Builder().build()
                    )
                }
                val request = PeriodicWorkRequestBuilder<PlantiMaintenanceWorker>(
                    6, TimeUnit.HOURS
                ).build()
                WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            }
        }
    }
}
