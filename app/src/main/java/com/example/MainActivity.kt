package com.example

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.PastDateBehavior
import com.example.ui.config.CountdownConfigScreen
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.theme.DaymarkTheme
import com.example.widget.DaymarkWidgetReceiver
import com.example.widget.MidnightRefreshScheduler
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        MidnightRefreshScheduler.scheduleNextMidnightRefresh(applicationContext)

        setContent {
            DaymarkTheme {
                val homeViewModel: HomeViewModel = viewModel()
                val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()

                var showConfigScreen by remember { mutableStateOf(false) }
                var editingConfig by remember { mutableStateOf<CountdownConfig?>(null) }
                var isSaving by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    homeViewModel.refreshToday()
                }

                if (showConfigScreen) {
                    BackHandler {
                        showConfigScreen = false
                        editingConfig = null
                    }

                    val targetConfig = editingConfig
                    CountdownConfigScreen(
                        isWidgetMode = targetConfig?.isPlacedWidget == true,
                        isEditingExisting = targetConfig != null,
                        initialTargetEpochDay = targetConfig?.targetEpochDay
                            ?: (CountdownCalculator.todayEpochDay() + 14L),
                        initialLabel = targetConfig?.label.orEmpty(),
                        initialPastBehavior = targetConfig?.pastBehavior
                            ?: PastDateBehavior.COUNT_SINCE,
                        isSaving = isSaving,
                        onCancel = {
                            showConfigScreen = false
                            editingConfig = null
                        },
                        onSave = { targetDay, label, pastBehavior ->
                            if (isSaving) return@CountdownConfigScreen
                            isSaving = true
                            homeViewModel.saveCountdown(
                                editingConfig = targetConfig,
                                targetEpochDay = targetDay,
                                label = label,
                                pastBehavior = pastBehavior,
                            ) {
                                isSaving = false
                                showConfigScreen = false
                                editingConfig = null
                            }
                        },
                    )
                } else {
                    HomeScreen(
                        uiState = uiState,
                        snackbarHostState = snackbarHostState,
                        onSelectPreviewSize = homeViewModel::selectPreviewSize,
                        onSelectCountdown = homeViewModel::selectCountdown,
                        onCreateNew = {
                            editingConfig = null
                            showConfigScreen = true
                        },
                        onEditCountdown = { config ->
                            editingConfig = config
                            showConfigScreen = true
                        },
                        onDeleteCountdown = homeViewModel::deleteCountdown,
                        onRequestPinWidget = { templateConfig ->
                            homeViewModel.preparePendingPinTemplate(templateConfig) {
                                val message = requestWidgetPin()
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(message)
                                }
                            }
                        },
                        onSyncWidgetsNow = {
                            homeViewModel.syncWidgetsNow {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        getString(R.string.home_synced_snackbar),
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    private fun requestWidgetPin(): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val appWidgetManager = AppWidgetManager.getInstance(this)
            val provider = ComponentName(this, DaymarkWidgetReceiver::class.java)
            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                val requested = appWidgetManager.requestPinAppWidget(provider, null, null)
                if (requested) {
                    return getString(R.string.home_pin_requested)
                }
            }
        }
        return getString(R.string.home_pin_not_supported)
    }
}
