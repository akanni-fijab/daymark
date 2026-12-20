package com.example.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CountdownRepository
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.PastDateBehavior
import com.example.model.WidgetPreviewSize
import com.example.widget.DaymarkWidgetUpdater
import com.example.widget.MidnightRefreshScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val countdowns: List<CountdownConfig> = emptyList(),
    val selectedCountdownId: String? = null,
    val previewSize: WidgetPreviewSize = WidgetPreviewSize.SQUARE_2X2,
    val todayEpochDay: Long = CountdownCalculator.todayEpochDay(),
    val isLoading: Boolean = true,
) {
    val activeCountdown: CountdownConfig?
        get() = countdowns.firstOrNull { it.id == selectedCountdownId } ?: countdowns.firstOrNull()
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CountdownRepository(application.applicationContext)
    private val selectedIdFlow = MutableStateFlow<String?>(null)
    private val previewSizeFlow = MutableStateFlow(WidgetPreviewSize.SQUARE_2X2)
    private val todayEpochDayFlow = MutableStateFlow(CountdownCalculator.todayEpochDay())

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeAllCountdowns(),
        selectedIdFlow,
        previewSizeFlow,
        todayEpochDayFlow,
    ) { countdowns, selectedId, previewSize, todayDay ->
        val validSelection = selectedId?.takeIf { id -> countdowns.any { it.id == id } }
            ?: countdowns.firstOrNull()?.id
        HomeUiState(
            countdowns = countdowns,
            selectedCountdownId = validSelection,
            previewSize = previewSize,
            todayEpochDay = todayDay,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState(),
    )

    fun refreshToday() {
        todayEpochDayFlow.value = CountdownCalculator.todayEpochDay()
    }

    fun selectCountdown(id: String) {
        selectedIdFlow.value = id
    }

    fun selectPreviewSize(size: WidgetPreviewSize) {
        previewSizeFlow.value = size
    }

    fun saveCountdown(
        editingConfig: CountdownConfig?,
        targetEpochDay: Long,
        label: String,
        pastBehavior: PastDateBehavior,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            val appContext = getApplication<Application>().applicationContext
            val widgetId = editingConfig?.appWidgetId
            if (widgetId != null) {
                DaymarkWidgetUpdater.saveAndUpdateWidget(
                    context = appContext,
                    appWidgetId = widgetId,
                    targetEpochDay = targetEpochDay,
                    label = label,
                    pastBehavior = pastBehavior,
                )
                selectedIdFlow.value = editingConfig.id
            } else {
                val savedId = repository.saveStandaloneCountdown(
                    existingId = editingConfig?.id,
                    targetEpochDay = targetEpochDay,
                    label = label,
                    pastBehavior = pastBehavior,
                )
                selectedIdFlow.value = savedId
            }
            todayEpochDayFlow.value = CountdownCalculator.todayEpochDay()
            onComplete()
        }
    }

    fun deleteCountdown(config: CountdownConfig) {
        if (config.isPlacedWidget) return
        viewModelScope.launch {
            repository.deleteCountdownById(config.id)
        }
    }

    fun preparePendingPinTemplate(config: CountdownConfig?, onReady: () -> Unit) {
        viewModelScope.launch {
            if (config != null) {
                repository.savePendingPinTemplate(
                    targetEpochDay = config.targetEpochDay,
                    label = config.label,
                    pastBehavior = config.pastBehavior,
                )
            }
            onReady()
        }
    }

    fun syncWidgetsNow(onDone: () -> Unit) {
        viewModelScope.launch {
            val appContext = getApplication<Application>().applicationContext
            todayEpochDayFlow.value = CountdownCalculator.todayEpochDay()
            DaymarkWidgetUpdater.refreshAllWidgets(appContext)
            MidnightRefreshScheduler.scheduleNextMidnightRefresh(appContext)
            onDone()
        }
    }
}
