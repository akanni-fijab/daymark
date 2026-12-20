package com.example.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.data.CountdownRepository
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.PastDateBehavior
import com.example.ui.config.CountdownConfigScreen
import com.example.ui.theme.DaymarkTheme
import kotlinx.coroutines.launch

/**
 * Launched automatically by the Android home screen when placing a new Daymark widget,
 * and whenever the user taps an existing Daymark widget to edit its target date or label.
 */
class WidgetConfigActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        // Default to CANCELED so backing out before saving cancels adding a new widget
        val cancelResult = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(Activity.RESULT_CANCELED, cancelResult)

        val repository = CountdownRepository(applicationContext)

        setContent {
            DaymarkTheme {
                var loaded by remember { mutableStateOf(false) }
                var existingConfig by remember { mutableStateOf<CountdownConfig?>(null) }
                var initialTargetDay by remember {
                    mutableStateOf(CountdownCalculator.todayEpochDay() + 14L)
                }
                var initialLabel by remember { mutableStateOf("") }
                var initialBehavior by remember { mutableStateOf(PastDateBehavior.COUNT_SINCE) }
                var isSaving by remember { mutableStateOf(false) }
                val coroutineScope = rememberCoroutineScope()

                LaunchedEffect(appWidgetId) {
                    val existing = repository.getWidgetConfig(appWidgetId)
                    if (existing != null) {
                        existingConfig = existing
                        initialTargetDay = existing.targetEpochDay
                        initialLabel = existing.label
                        initialBehavior = existing.pastBehavior
                    } else {
                        val pendingTemplate = repository.consumePendingPinTemplate()
                        if (pendingTemplate != null) {
                            initialTargetDay = pendingTemplate.targetEpochDay
                            initialLabel = pendingTemplate.label
                            initialBehavior = pendingTemplate.pastBehavior
                        }
                    }
                    loaded = true
                }

                if (!loaded) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else {
                    CountdownConfigScreen(
                        isWidgetMode = true,
                        isEditingExisting = existingConfig != null,
                        initialTargetEpochDay = initialTargetDay,
                        initialLabel = initialLabel,
                        initialPastBehavior = initialBehavior,
                        isSaving = isSaving,
                        onCancel = { finish() },
                        onSave = { targetDay, label, pastBehavior ->
                            if (isSaving) return@CountdownConfigScreen
                            isSaving = true
                            coroutineScope.launch {
                                DaymarkWidgetUpdater.saveAndUpdateWidget(
                                    context = applicationContext,
                                    appWidgetId = appWidgetId,
                                    targetEpochDay = targetDay,
                                    label = label,
                                    pastBehavior = pastBehavior,
                                )
                                val resultIntent = Intent().putExtra(
                                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                                    appWidgetId,
                                )
                                setResult(Activity.RESULT_OK, resultIntent)
                                finish()
                            }
                        },
                    )
                }
            }
        }
    }
}
