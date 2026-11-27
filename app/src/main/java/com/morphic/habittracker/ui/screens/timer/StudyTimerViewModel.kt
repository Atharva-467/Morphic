package com.morphic.habittracker.ui.screens.timer

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.timer.StudyTimerManager
import com.morphic.habittracker.timer.StudyTimerService
import com.morphic.habittracker.ui.navigation.StudyTimerRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StudyTimerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @param:ApplicationContext private val context: Context,
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val timerManager: StudyTimerManager,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val route: StudyTimerRoute = savedStateHandle.toRoute()
    private val habitId: String = route.habitId

    private val showLeaveDialog = MutableStateFlow(false)

    private val _navigationEvents = MutableSharedFlow<TimerNavEvent>(extraBufferCapacity = 2)
    val navigationEvents: SharedFlow<TimerNavEvent> = _navigationEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            val habit = habitRepository.getHabitById(habitId) ?: return@launch
            val settings = settingsRepository.getSettingsSnapshot()
            val logicalToday = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
            val loggedToday = habitRepository.getCompletion(habit.id, logicalToday.toEpochDay())?.value ?: 0
            val remainingMinutes = (habit.dailyGoalMinutes - loggedToday)
                .takeIf { it > 0 }
                ?: habit.dailyGoalMinutes
            timerManager.prepareSession(
                habitId = habit.id,
                habitName = habit.name,
                targetMinutes = remainingMinutes,
            )
        }
    }

    val uiState: StateFlow<StudyTimerUiState> = combine(
        habitRepository.observeHabitById(habitId),
        habitRepository.observeCompletionsForHabit(habitId),
        settingsRepository.settings,
        timerManager.state,
        showLeaveDialog,
    ) { habit, completions, settings, session, leaveDialog ->
        if (habit == null) {
            return@combine StudyTimerUiState(isLoading = false, habitId = habitId)
        }
        val logicalToday = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
        val loggedToday = completions.firstOrNull { it.epochDay == logicalToday.toEpochDay() }?.value ?: 0

        StudyTimerUiState(
            isLoading = false,
            habitId = habit.id,
            habitName = habit.name,
            colorArgb = habit.colorArgb,
            dailyGoalMinutes = habit.dailyGoalMinutes,
            loggedMinutesToday = loggedToday,
            mode = session.mode,
            elapsedSeconds = session.elapsedSeconds,
            targetSeconds = session.targetSeconds,
            formattedTime = StudyTimerService.formatDurationSeconds(session.displaySeconds),
            progressFraction = session.progressFraction,
            isRunning = session.isRunning,
            hasStarted = session.hasStarted,
            showLeaveRunningDialog = leaveDialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudyTimerUiState(habitId = habitId),
    )

    fun onEvent(event: StudyTimerUiEvent) {
        when (event) {
            StudyTimerUiEvent.TogglePlayPause -> {
                if (timerManager.state.value.isRunning) {
                    StudyTimerService.pause(context)
                } else {
                    StudyTimerService.startOrResume(context)
                }
            }
            StudyTimerUiEvent.Reset -> {
                StudyTimerService.pause(context)
                timerManager.reset()
            }
            is StudyTimerUiEvent.ModeSelected -> {
                timerManager.switchMode(event.mode)
            }
            StudyTimerUiEvent.FinishAndLog -> {
                val minutes = timerManager.state.value.roundedMinutesToLog()
                StudyTimerService.finishAndLog(context)
                _navigationEvents.tryEmit(TimerNavEvent.Finished(loggedMinutes = minutes))
            }
            StudyTimerUiEvent.BackClicked -> {
                if (timerManager.state.value.hasStarted) {
                    showLeaveDialog.value = true
                } else {
                    _navigationEvents.tryEmit(TimerNavEvent.NavigateBack)
                }
            }
            StudyTimerUiEvent.DismissLeaveDialog -> {
                showLeaveDialog.value = false
            }
            StudyTimerUiEvent.StopAndDiscard -> {
                showLeaveDialog.value = false
                StudyTimerService.stopAndDiscard(context)
                _navigationEvents.tryEmit(TimerNavEvent.NavigateBack)
            }
        }
    }

    fun keepRunningAndNavigateBack() {
        showLeaveDialog.value = false
        _navigationEvents.tryEmit(TimerNavEvent.NavigateBack)
    }

    sealed interface TimerNavEvent {
        data object NavigateBack : TimerNavEvent
        data class Finished(val loggedMinutes: Int) : TimerNavEvent
    }
}
