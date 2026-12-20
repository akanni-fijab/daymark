package com.example.model

enum class PastDateBehavior {
    COUNT_SINCE,
    SHOW_PASSED;

    companion object {
        fun fromStored(value: String?): PastDateBehavior =
            entries.firstOrNull { it.name == value } ?: COUNT_SINCE
    }
}

data class CountdownConfig(
    val id: String,
    val appWidgetId: Int?,
    val targetEpochDay: Long,
    val label: String,
    val pastBehavior: PastDateBehavior = PastDateBehavior.COUNT_SINCE,
) {
    val isPlacedWidget: Boolean get() = appWidgetId != null
}

sealed interface CountdownStatus {
    data class Upcoming(val daysRemaining: Long) : CountdownStatus
    data object Today : CountdownStatus
    data class DaysSince(val daysElapsed: Long) : CountdownStatus
    data object Passed : CountdownStatus
}

data class CountdownDisplay(
    val status: CountdownStatus,
    val primaryText: String,
    val unitText: String,
    val subtitleText: String,
    val formattedShortDate: String,
    val formattedFullDate: String,
    val isToday: Boolean,
    val isPast: Boolean,
)

enum class WidgetPreviewSize {
    COMPACT_2X1,
    SQUARE_2X2,
    WIDE_4X2,
}
