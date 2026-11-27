package com.morphic.habittracker.ui.screens.detail

import androidx.compose.runtime.Immutable
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.ui.theme.HabitSwatches
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@Immutable
data class DayEditorState(
    val date: LocalDate,
    val formattedDate: String,
    val isCheckHabit: Boolean,
    val dailyGoalMinutes: Int,
    val isCompleted: Boolean,
    val minutesText: String,
    val note: String,
    val minutesError: String? = null,
)

@Immutable
data class HistoryNoteItem(
    val epochDay: Long,
    val date: LocalDate,
    val formattedDate: String,
    val summaryValue: String,
    val isMet: Boolean,
    val note: String?,
)

@Immutable
data class HabitDetailUiState(
    val isLoading: Boolean = true,
    val habitMissing: Boolean = false,
    val habitId: String = "",
    val habitName: String = "",
    val habitType: HabitType = HabitType.CHECK,
    val iconKey: String = "code",
    val colorArgb: Long = HabitSwatches.Indigo.colorArgb,
    val dailyGoalMinutes: Int = 1,
    val isArchived: Boolean = false,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val streakUnitSuffix: String = "d",
    val thirdMetricLabel: String = "COMPLETION",
    val thirdMetricValue: String = "0%",
    val totalMetDays: Int = 0,
    val displayedMonth: YearMonth = YearMonth.of(2026, 11),
    val displayedMonthTitle: String = "",
    val canGoNextMonth: Boolean = false,
    val today: LocalDate = LocalDate.of(2026, 11, 28),
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val heatmapLevelsByDate: Map<LocalDate, Int> = emptyMap(),
    val selectedDate: LocalDate? = null,
    val dayEditorState: DayEditorState? = null,
    val recentHistory: List<HistoryNoteItem> = emptyList(),
    val showDeleteConfirmation: Boolean = false,
) {
    companion object {
        fun fromHabit(habit: Habit): HabitDetailUiState = HabitDetailUiState(
            isLoading = false,
            habitId = habit.id,
            habitName = habit.name,
            habitType = habit.type,
            iconKey = habit.iconKey,
            colorArgb = habit.colorArgb,
            dailyGoalMinutes = habit.dailyGoalMinutes,
            isArchived = habit.archived,
        )
    }
}

sealed interface HabitDetailUiEvent {
    data object PreviousMonth : HabitDetailUiEvent
    data object NextMonth : HabitDetailUiEvent
    data class DayClicked(val date: LocalDate) : HabitDetailUiEvent
    data object DismissDayEditor : HabitDetailUiEvent
    data class DayEditorCompletedChanged(val completed: Boolean) : HabitDetailUiEvent
    data class DayEditorMinutesChanged(val text: String) : HabitDetailUiEvent
    data class DayEditorNoteChanged(val note: String) : HabitDetailUiEvent
    data object SaveDayEditor : HabitDetailUiEvent
    data object ToggleArchive : HabitDetailUiEvent
    data object RequestDelete : HabitDetailUiEvent
    data object DismissDelete : HabitDetailUiEvent
    data object ConfirmDelete : HabitDetailUiEvent
}
