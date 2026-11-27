package com.morphic.habittracker.ui.screens.today

import androidx.compose.runtime.Immutable
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import java.time.LocalDate

@Immutable
data class TodayHabitUiItem(
    val id: String,
    val name: String,
    val type: HabitType,
    val scheduleType: ScheduleType,
    val scheduleLabel: String,
    val colorArgb: Long,
    val iconKey: String,
    val isMetToday: Boolean,
    val loggedMinutesToday: Int,
    val dailyGoalMinutes: Int,
    val todayNote: String,
    val streakCount: Int,
    val streakUnitSuffix: String,
    val weeklyProgress: Pair<Int, Int>?,
)

@Immutable
data class TodayUiState(
    val isLoading: Boolean = true,
    val logicalToday: LocalDate = LocalDate.of(2026, 1, 1),
    val formattedDate: String = "",
    val isInRolloverWindow: Boolean = false,
    val rolloverBadgeText: String? = null,
    val dueTodayItems: List<TodayHabitUiItem> = emptyList(),
    val weeklyTargetItems: List<TodayHabitUiItem> = emptyList(),
    val completedTodayItems: List<TodayHabitUiItem> = emptyList(),
    val isCompletedSectionExpanded: Boolean = true,
    val completedDueCount: Int = 0,
    val totalDueCount: Int = 0,
    val totalStudyMinutesToday: Int = 0,
    val hasAnyActiveHabits: Boolean = false,
    val showBackupReminderBanner: Boolean = false,
    val showNotificationBanner: Boolean = false,
    val notificationsEnabledInSettings: Boolean = false,
    val notificationBannerDismissed: Boolean = false,
    val quickLogTarget: TodayHabitUiItem? = null,
) {
    val dailyProgressFraction: Float
        get() = if (totalDueCount <= 0) 0f else (completedDueCount.toFloat() / totalDueCount.toFloat()).coerceIn(0f, 1f)
}

sealed interface TodayUiEvent {
    data class ToggleHabit(val habitId: String) : TodayUiEvent
    data class OpenQuickLog(val habitId: String) : TodayUiEvent
    data object DismissQuickLog : TodayUiEvent
    data class SaveQuickLog(val habitId: String, val minutesToAdd: Int, val note: String?) : TodayUiEvent
    data object ToggleCompletedSection : TodayUiEvent
    data object DismissBackupBanner : TodayUiEvent
    data object DismissNotificationBanner : TodayUiEvent
}

@Immutable
data class TodaySnackbarUndo(
    val habitId: String,
    val habitName: String,
    val epochDay: Long,
    val previousValue: Int?,
    val previousNote: String?,
)
