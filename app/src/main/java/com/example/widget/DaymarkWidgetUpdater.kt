package com.example.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.example.data.CountdownRepository
import com.example.model.CountdownCalculator
import com.example.model.PastDateBehavior

/**
 * Coordinates persisting countdown changes and pushing reactive updates to Glance widget instances.
 */
object DaymarkWidgetUpdater {

    suspend fun saveAndUpdateWidget(
        context: Context,
        appWidgetId: Int,
        targetEpochDay: Long,
        label: String,
        pastBehavior: PastDateBehavior,
    ) {
        val appContext = context.applicationContext
        val repository = CountdownRepository(appContext)
        repository.saveWidgetConfig(
            appWidgetId = appWidgetId,
            targetEpochDay = targetEpochDay,
            label = label,
            pastBehavior = pastBehavior,
        )

        val glanceManager = GlanceAppWidgetManager(appContext)
        val glanceId = runCatching { glanceManager.getGlanceIdBy(appWidgetId) }.getOrNull()
        if (glanceId != null) {
            val today = CountdownCalculator.todayEpochDay()
            updateAppWidgetState(appContext, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                prefs.toMutablePreferences().apply {
                    this[DaymarkWidget.KEY_TARGET_EPOCH_DAY] = targetEpochDay
                    this[DaymarkWidget.KEY_LABEL] = label.trim()
                    this[DaymarkWidget.KEY_PAST_BEHAVIOR] = pastBehavior.name
                    this[DaymarkWidget.KEY_LAST_SYNC_DAY] = today
                }
            }
            DaymarkWidget().update(appContext, glanceId)
        }

        MidnightRefreshScheduler.scheduleNextMidnightRefresh(appContext)
    }

    suspend fun refreshAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val repository = CountdownRepository(appContext)
        val glanceManager = GlanceAppWidgetManager(appContext)
        val glanceIds = glanceManager.getGlanceIds(DaymarkWidget::class.java)
        val today = CountdownCalculator.todayEpochDay()
        val widget = DaymarkWidget()

        for (glanceId in glanceIds) {
            val appWidgetId = glanceManager.getAppWidgetId(glanceId)
            val stored = repository.getWidgetConfig(appWidgetId)
            updateAppWidgetState(appContext, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                prefs.toMutablePreferences().apply {
                    if (stored != null) {
                        this[DaymarkWidget.KEY_TARGET_EPOCH_DAY] = stored.targetEpochDay
                        this[DaymarkWidget.KEY_LABEL] = stored.label
                        this[DaymarkWidget.KEY_PAST_BEHAVIOR] = stored.pastBehavior.name
                    }
                    this[DaymarkWidget.KEY_LAST_SYNC_DAY] = today
                }
            }
            widget.update(appContext, glanceId)
        }
    }
}
