package com.arshiaexplains.planti

import android.app.Application
import com.arshiaexplains.planti.data.local.PlantiDatabase
import com.arshiaexplains.planti.data.preferences.PlantiPreferences
import com.arshiaexplains.planti.data.repository.PlantiRepository
import com.arshiaexplains.planti.reminder.PlantiMaintenanceWorker
import com.arshiaexplains.planti.reminder.PlantiReminderScheduler
import com.arshiaexplains.planti.widget.PlantiWidgetSyncDelegate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PlantiApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: PlantiDatabase
        private set

    lateinit var preferences: PlantiPreferences
        private set

    lateinit var reminderScheduler: PlantiReminderScheduler
        private set

    lateinit var repository: PlantiRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = PlantiDatabase.getInstance(this)
        preferences = PlantiPreferences(this)
        reminderScheduler = PlantiReminderScheduler(this, database, preferences)
        val widgetSyncDelegate = PlantiWidgetSyncDelegate(this)
        repository = PlantiRepository(
            database = database,
            reminderSyncDelegate = reminderScheduler,
            widgetSyncDelegate = widgetSyncDelegate
        )

        appScope.launch {
            repository.ensureBuiltInCategories()
            val settings = preferences.getSettingsSnapshot()
            reminderScheduler.ensureNotificationChannel(settings.language)
        }
        PlantiMaintenanceWorker.schedulePeriodicMaintenance(this)
    }
}
