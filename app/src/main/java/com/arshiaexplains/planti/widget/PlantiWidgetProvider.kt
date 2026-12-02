package com.arshiaexplains.planti.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.arshiaexplains.planti.MainActivity
import com.arshiaexplains.planti.PlantiApplication
import com.arshiaexplains.planti.R
import com.arshiaexplains.planti.data.repository.WidgetSyncDelegate
import com.arshiaexplains.planti.domain.date.PlantiCalendarEngine
import com.arshiaexplains.planti.util.LocaleContextHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PlantiWidgetSyncDelegate(private val context: Context) : WidgetSyncDelegate {
    override fun requestWidgetUpdate() {
        PlantiWidgetProvider.updateAllWidgets(context)
    }
}

class PlantiWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        refreshWidgetsAsync(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_WIDGET_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PlantiWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                refreshWidgetsAsync(context, manager, ids)
            }
        }
    }

    private fun refreshWidgetsAsync(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? PlantiApplication ?: return@launch
                val settings = app.preferences.getSettingsSnapshot()
                val isPersian = settings.language.isPersian
                val localized = LocaleContextHelper.wrapContext(context, settings.language)

                val todayEpochDay = PlantiCalendarEngine.todayEpochDay()
                val todayTasks = app.repository.getTasksForDaySnapshot(todayEpochDay)
                val total = todayTasks.size
                val completed = todayTasks.count { it.isCompleted }
                val percent = if (total == 0) 0 else ((completed * 100f) / total).toInt().coerceIn(0, 100)

                val dateLabel = PlantiCalendarEngine.formatFullDate(todayEpochDay, isPersian)
                val percentLabel = PlantiCalendarEngine.formatPercent(percent, isPersian)
                val summaryLabel = localized.getString(
                    R.string.widget_summary_format,
                    PlantiCalendarEngine.formatNumber(completed, isPersian),
                    PlantiCalendarEngine.formatNumber(total, isPersian)
                )

                val openAppIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val openAppPending = PendingIntent.getActivity(
                    context,
                    7001,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val quickAddIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(MainActivity.EXTRA_OPEN_QUICK_ADD, true)
                }
                val quickAddPending = PendingIntent.getActivity(
                    context,
                    7002,
                    quickAddIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val refreshIntent = Intent(context, PlantiWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET_REFRESH
                }
                val refreshPending = PendingIntent.getBroadcast(
                    context,
                    7003,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val taskSlotIds = intArrayOf(
                    R.id.widget_task_1,
                    R.id.widget_task_2,
                    R.id.widget_task_3,
                    R.id.widget_task_4
                )

                appWidgetIds.forEach { widgetId ->
                    val views = RemoteViews(context.packageName, R.layout.planti_widget_layout)
                    views.setTextViewText(R.id.widget_title, localized.getString(R.string.app_name))
                    views.setTextViewText(R.id.widget_date, dateLabel)
                    views.setTextViewText(R.id.widget_percent_badge, percentLabel)
                    views.setProgressBar(R.id.widget_progress, 100, percent, false)
                    views.setTextViewText(R.id.widget_summary, summaryLabel)
                    views.setTextViewText(R.id.widget_empty, localized.getString(R.string.widget_empty_message))

                    views.setOnClickPendingIntent(R.id.widget_root, openAppPending)
                    views.setOnClickPendingIntent(R.id.widget_btn_add, quickAddPending)
                    views.setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPending)

                    if (todayTasks.isEmpty()) {
                        views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
                        views.setViewVisibility(R.id.widget_tasks_container, View.GONE)
                    } else {
                        views.setViewVisibility(R.id.widget_empty, View.GONE)
                        views.setViewVisibility(R.id.widget_tasks_container, View.VISIBLE)
                        val visibleTasks = todayTasks.take(taskSlotIds.size)
                        taskSlotIds.forEachIndexed { index, viewId ->
                            val item = visibleTasks.getOrNull(index)
                            if (item != null) {
                                val prefix = if (item.isCompleted) "✓ " else "• "
                                val timeSuffix = item.startTimeMinutes?.let {
                                    "  (${PlantiCalendarEngine.formatTime(it, isPersian)})"
                                }.orEmpty()
                                views.setTextViewText(viewId, "$prefix${item.title}$timeSuffix")
                                views.setViewVisibility(viewId, View.VISIBLE)
                            } else {
                                views.setViewVisibility(viewId, View.GONE)
                            }
                        }
                    }
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_WIDGET_REFRESH = "com.arshiaexplains.planti.ACTION_WIDGET_REFRESH"

        fun updateAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, PlantiWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(appContext, PlantiWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                appContext.sendBroadcast(intent)
            }
        }
    }
}
