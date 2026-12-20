package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.example.data.CountdownRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DaymarkWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = DaymarkWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        MidnightRefreshScheduler.scheduleNextMidnightRefresh(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        MidnightRefreshScheduler.scheduleNextMidnightRefresh(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val appContext = context.applicationContext
        val repository = CountdownRepository(appContext)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            appWidgetIds.forEach { widgetId ->
                repository.deleteWidgetConfig(widgetId)
            }
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        MidnightRefreshScheduler.cancelScheduledRefreshes(context)
    }
}
