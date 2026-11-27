package com.morphic.habittracker.ui.screens.stats

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import java.time.LocalDate

@Immutable
data class StatsFilterChipItem(
    val habitId: String?,
    val label: String,
    val colorArgb: Long?,
)

enum class StudyRangeOption(val days: Int, val label: String) {
    SEVEN_DAYS(7, "7D"),
    THIRTY_DAYS(30, "30D"),
}

@Immutable
data class ChartBarPoint(
    val label: String,
    val minutes: Int,
)

@Immutable
data class ChartTrendPoint(
    val label: String,
    val completionPercent: Int,
)

@Immutable
data class StatsUiState(
    val isLoading: Boolean = true,
    val hasAnyHabits: Boolean = false,
    val filterChips: List<StatsFilterChipItem> = emptyList(),
    val selectedHabitId: String? = null,
    val selectedAccentColorArgb: Long? = null,
    val studyRange: StudyRangeOption = StudyRangeOption.SEVEN_DAYS,
    val weeklyCompletionPercent: Int = 0,
    val monthlyCompletionPercent: Int = 0,
    val totalStudyWeekFormatted: String = "0m",
    val totalStudyAllTimeFormatted: String = "0m",
    val bestActiveStreak: Int = 0,
    val today: LocalDate = LocalDate.of(2026, 11, 28),
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val heatmapLevelsByDate: Map<LocalDate, Int> = emptyMap(),
    val dailyStudyBars: List<ChartBarPoint> = emptyList(),
    val weeklyConsistencyTrend: List<ChartTrendPoint> = emptyList(),
)

sealed interface StatsUiEvent {
    data class FilterSelected(val habitId: String?) : StatsUiEvent
    data class StudyRangeSelected(val range: StudyRangeOption) : StatsUiEvent
}
