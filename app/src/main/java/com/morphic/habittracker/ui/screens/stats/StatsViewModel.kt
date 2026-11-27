package com.morphic.habittracker.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.domain.usecase.BuildStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class StatsViewModel @Inject constructor(
    habitRepository: HabitRepository,
    settingsRepository: SettingsRepository,
    private val buildStatsUseCase: BuildStatsUseCase,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val selectedHabitId = MutableStateFlow<String?>(null)
    private val selectedRange = MutableStateFlow(StudyRangeOption.SEVEN_DAYS)

    private val shortDayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
    private val monthDayFormatter = DateTimeFormatter.ofPattern("M/d", Locale.getDefault())

    val uiState: StateFlow<StatsUiState> = combine(
        habitRepository.observeActiveHabits(),
        habitRepository.observeAllCompletions(),
        settingsRepository.settings,
        selectedHabitId,
        selectedRange,
    ) { habits, completions, settings, habitFilter, range ->
        val effectiveFilter = habitFilter?.takeIf { id -> habits.any { it.id == id } }
        val selectedHabit = effectiveFilter?.let { id -> habits.firstOrNull { it.id == id } }
        val today = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)

        val chips = buildList {
            add(StatsFilterChipItem(habitId = null, label = "All Habits", colorArgb = null))
            habits.forEach { habit ->
                add(
                    StatsFilterChipItem(
                        habitId = habit.id,
                        label = habit.name,
                        colorArgb = habit.colorArgb,
                    )
                )
            }
        }

        val overview = buildStatsUseCase.buildOverviewStats(
            habits = habits,
            completions = completions,
            today = today,
            weekStartDay = settings.weekStartDay,
            filterHabitId = effectiveFilter,
            barDaysCount = range.days,
            trendWeeksCount = 8,
            heatmapWeeksCount = 20,
        )

        val bars = overview.dailyStudyMinutes.map { point ->
            val label = if (range == StudyRangeOption.SEVEN_DAYS) {
                point.date.format(shortDayFormatter)
            } else {
                point.date.format(monthDayFormatter)
            }
            ChartBarPoint(label = label, minutes = point.minutes)
        }

        val trends = overview.weeklyCompletionTrend.map { point ->
            ChartTrendPoint(
                label = point.weekStartDate.format(monthDayFormatter),
                completionPercent = (point.completionRate * 100f).roundToInt().coerceIn(0, 100),
            )
        }

        StatsUiState(
            isLoading = false,
            hasAnyHabits = habits.isNotEmpty(),
            filterChips = chips,
            selectedHabitId = effectiveFilter,
            selectedAccentColorArgb = selectedHabit?.colorArgb,
            studyRange = range,
            weeklyCompletionPercent = (overview.weeklyCompletionRate * 100f).roundToInt().coerceIn(0, 100),
            monthlyCompletionPercent = (overview.monthlyCompletionRate * 100f).roundToInt().coerceIn(0, 100),
            totalStudyWeekFormatted = formatDuration(overview.totalStudyMinutesThisWeek),
            totalStudyAllTimeFormatted = formatDuration(overview.totalStudyMinutesAllTime),
            bestActiveStreak = overview.bestActiveStreak,
            today = today,
            weekStartDay = settings.weekStartDay,
            heatmapLevelsByDate = overview.heatmapLevelsByDate,
            dailyStudyBars = bars,
            weeklyConsistencyTrend = trends,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState(),
    )

    fun onEvent(event: StatsUiEvent) {
        when (event) {
            is StatsUiEvent.FilterSelected -> selectedHabitId.value = event.habitId
            is StatsUiEvent.StudyRangeSelected -> selectedRange.value = event.range
        }
    }

    private fun formatDuration(totalMinutes: Long): String {
        if (totalMinutes <= 0L) return "0m"
        val hours = totalMinutes / 60L
        val mins = totalMinutes % 60L
        return when {
            hours == 0L -> "${mins}m"
            mins == 0L -> "${hours}h"
            else -> "${hours}h ${mins}m"
        }
    }
}
