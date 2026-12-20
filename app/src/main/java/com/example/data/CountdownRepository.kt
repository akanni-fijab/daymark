package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CountdownConfig
import com.example.model.PastDateBehavior
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.daymarkDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "daymark_countdowns",
)

/**
 * Local DataStore-backed repository storing countdown configurations per home screen widget ID
 * as well as standalone countdowns managed inside the companion app.
 */
class CountdownRepository(private val context: Context) {

    private val dataStore: DataStore<Preferences>
        get() = context.applicationContext.daymarkDataStore

    fun observeAllCountdowns(): Flow<List<CountdownConfig>> =
        dataStore.data.map { prefs ->
            val ids = prefs[KEY_ENTRY_IDS].orEmpty()
            ids.mapNotNull { id -> readEntry(prefs, id) }
                .sortedWith(
                    compareByDescending<CountdownConfig> { it.isPlacedWidget }
                        .thenBy { it.targetEpochDay },
                )
        }

    suspend fun getWidgetConfig(appWidgetId: Int): CountdownConfig? {
        val prefs = dataStore.data.first()
        return readEntry(prefs, widgetEntryId(appWidgetId))
    }

    suspend fun getCountdownById(id: String): CountdownConfig? {
        val prefs = dataStore.data.first()
        return readEntry(prefs, id)
    }

    suspend fun saveWidgetConfig(
        appWidgetId: Int,
        targetEpochDay: Long,
        label: String,
        pastBehavior: PastDateBehavior,
    ) {
        val id = widgetEntryId(appWidgetId)
        dataStore.edit { prefs ->
            val updatedIds = prefs[KEY_ENTRY_IDS].orEmpty() + id
            prefs[KEY_ENTRY_IDS] = updatedIds
            prefs[targetDayKey(id)] = targetEpochDay
            prefs[labelKey(id)] = label.trim()
            prefs[pastBehaviorKey(id)] = pastBehavior.name
        }
    }

    suspend fun saveStandaloneCountdown(
        existingId: String?,
        targetEpochDay: Long,
        label: String,
        pastBehavior: PastDateBehavior,
    ): String {
        val id = existingId ?: "saved_${System.currentTimeMillis()}"
        dataStore.edit { prefs ->
            val updatedIds = prefs[KEY_ENTRY_IDS].orEmpty() + id
            prefs[KEY_ENTRY_IDS] = updatedIds
            prefs[targetDayKey(id)] = targetEpochDay
            prefs[labelKey(id)] = label.trim()
            prefs[pastBehaviorKey(id)] = pastBehavior.name
        }
        return id
    }

    suspend fun deleteWidgetConfig(appWidgetId: Int) {
        deleteCountdownById(widgetEntryId(appWidgetId))
    }

    suspend fun deleteCountdownById(id: String) {
        dataStore.edit { prefs ->
            prefs[KEY_ENTRY_IDS] = prefs[KEY_ENTRY_IDS].orEmpty() - id
            prefs.remove(targetDayKey(id))
            prefs.remove(labelKey(id))
            prefs.remove(pastBehaviorKey(id))
        }
    }

    suspend fun savePendingPinTemplate(
        targetEpochDay: Long,
        label: String,
        pastBehavior: PastDateBehavior,
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_PENDING_TARGET_DAY] = targetEpochDay
            prefs[KEY_PENDING_LABEL] = label.trim()
            prefs[KEY_PENDING_BEHAVIOR] = pastBehavior.name
        }
    }

    suspend fun consumePendingPinTemplate(): CountdownConfig? {
        var result: CountdownConfig? = null
        dataStore.edit { prefs ->
            val day = prefs[KEY_PENDING_TARGET_DAY]
            if (day != null) {
                result = CountdownConfig(
                    id = "pending",
                    appWidgetId = null,
                    targetEpochDay = day,
                    label = prefs[KEY_PENDING_LABEL].orEmpty(),
                    pastBehavior = PastDateBehavior.fromStored(prefs[KEY_PENDING_BEHAVIOR]),
                )
                prefs.remove(KEY_PENDING_TARGET_DAY)
                prefs.remove(KEY_PENDING_LABEL)
                prefs.remove(KEY_PENDING_BEHAVIOR)
            }
        }
        return result
    }

    private fun readEntry(prefs: Preferences, id: String): CountdownConfig? {
        val targetDay = prefs[targetDayKey(id)] ?: return null
        val label = prefs[labelKey(id)].orEmpty()
        val behavior = PastDateBehavior.fromStored(prefs[pastBehaviorKey(id)])
        val widgetId = if (id.startsWith(WIDGET_PREFIX)) {
            id.removePrefix(WIDGET_PREFIX).toIntOrNull()
        } else {
            null
        }
        return CountdownConfig(
            id = id,
            appWidgetId = widgetId,
            targetEpochDay = targetDay,
            label = label,
            pastBehavior = behavior,
        )
    }

    companion object {
        private const val WIDGET_PREFIX = "widget_"
        private val KEY_ENTRY_IDS = stringSetPreferencesKey("entry_ids")
        private val KEY_PENDING_TARGET_DAY = longPreferencesKey("pending_pin_target_day")
        private val KEY_PENDING_LABEL = stringPreferencesKey("pending_pin_label")
        private val KEY_PENDING_BEHAVIOR = stringPreferencesKey("pending_pin_behavior")

        fun widgetEntryId(appWidgetId: Int): String = "$WIDGET_PREFIX$appWidgetId"

        private fun targetDayKey(id: String) = longPreferencesKey("${id}_target_day")
        private fun labelKey(id: String) = stringPreferencesKey("${id}_label")
        private fun pastBehaviorKey(id: String) = stringPreferencesKey("${id}_past_behavior")
    }
}
