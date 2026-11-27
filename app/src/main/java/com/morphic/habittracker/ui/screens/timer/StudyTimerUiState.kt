package com.morphic.habittracker.ui.screens.timer

import androidx.compose.runtime.Immutable
import com.morphic.habittracker.timer.TimerMode
import com.morphic.habittracker.ui.theme.HabitSwatches

@Immutable
data class StudyTimerUiState(
    val isLoading: Boolean = true,
    val habitId: String = "",
    val habitName: String = "",
    val colorArgb: Long = HabitSwatches.Indigo.colorArgb,
    val dailyGoalMinutes: Int = 30,
    val loggedMinutesToday: Int = 0,
    val mode: TimerMode = TimerMode.COUNTDOWN,
    val elapsedSeconds: Long = 0L,
    val targetSeconds: Long = 30 * 60L,
    val formattedTime: String = "30:00",
    val progressFraction: Float = 0f,
    val isRunning: Boolean = false,
    val hasStarted: Boolean = false,
    val showLeaveRunningDialog: Boolean = false,
)

sealed interface StudyTimerUiEvent {
    data object TogglePlayPause : StudyTimerUiEvent
    data object Reset : StudyTimerUiEvent
    data class ModeSelected(val mode: TimerMode) : StudyTimerUiEvent
    data object FinishAndLog : StudyTimerUiEvent
    data object BackClicked : StudyTimerUiEvent
    data object DismissLeaveDialog : StudyTimerUiEvent
    data object StopAndDiscard : StudyTimerUiEvent
}
