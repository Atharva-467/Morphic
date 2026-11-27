package com.morphic.habittracker.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.StreakUnit
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.domain.usecase.BuildStatsUseCase
import com.morphic.habittracker.domain.usecase.LogTimedStudyUseCase
import com.morphic.habittracker.notifications.ReminderScheduler
import com.morphic.habittracker.ui.navigation.HabitDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class HabitDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val buildStatsUseCase: BuildStatsUseCase,
    private val logTimedStudyUseCase: LogTimedStudyUseCase,
    private val reminderScheduler: ReminderScheduler,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val route: HabitDetailRoute = savedStateHandle.toRoute()
    private val habitId: String = route.habitId

    private val displayedMonth = MutableStateFlow<YearMonth?>(null)
    private val dayEditorState = MutableStateFlow<DayEditorState?>(null)
    private val showDeleteDialog = MutableStateFlow(false)

    private val _deletedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val deletedEvents: SharedFlow<Unit> = _deletedEvents.asSharedFlow()

    private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
    private val dayFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())

    private var latestHabit: Habit? = null
    private var latestCompletions: List<Completion> = emptyList()

    val uiState: StateFlow<HabitDetailUiState> = combine(
        habitRepository.observeHabitById(habitId),
        habitRepository.observeCompletionsForHabit(habitId),
        settingsRepository.settings,
        displayedMonth,
        combine(dayEditorState, showDeleteDialog) { editor, deleteDialog -> editor to deleteDialog },
    ) { habit, completions, settings, monthOverride, (editor, deleteDialog) ->
        latestHabit = habit
        latestCompletions = completions

        if (habit == null) {
            return@combine HabitDetailUiState(
                isLoading = false,
                habitMissing = true,
                habitId = habitId,
            )
        }

        val today = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
        val currentMonth = YearMonth.from(today)
        val activeMonth = (monthOverride ?: currentMonth).let { m ->
            if (m.isAfter(currentMonth)) currentMonth else m
        }

        val stats = buildStatsUseCase.buildHabitDetailStats(
            habit = habit,
            completions = completions,
            today = today,
            weekStartDay = settings.weekStartDay,
        )

        val unitSuffix = if (stats.streakInfo.unit == StreakUnit.WEEKS) "w" else "d"
        val (thirdLabel, thirdValue) = if (habit.type == HabitType.TIMED) {
            "TOTAL TIME" to formatTotalMinutes(stats.totalStudyMinutes)
        } else {
            "COMPLETION" to "${(stats.completionRate * 100f).roundToInt()}%"
        }

        val recentHistory = completions
            .sortedByDescending { it.epochDay }
            .take(20)
            .map { completion ->
                val date = LocalDate.ofEpochDay(completion.epochDay)
                val summary = if (habit.type == HabitType.TIMED) {
                    "${completion.value} / ${habit.dailyGoalMinutes} min"
                } else {
                    if (completion.value >= 1) "Completed" else "Logged"
                }
                HistoryNoteItem(
                    epochDay = completion.epochDay,
                    date = date,
                    formattedDate = date.format(dayFormatter),
                    summaryValue = summary,
                    isMet = habit.isMetByValue(completion.value),
                    note = completion.note,
                )
            }

        HabitDetailUiState(
            isLoading = false,
            habitMissing = false,
            habitId = habit.id,
            habitName = habit.name,
            habitType = habit.type,
            iconKey = habit.iconKey,
            colorArgb = habit.colorArgb,
            dailyGoalMinutes = habit.dailyGoalMinutes,
            isArchived = habit.archived,
            currentStreak = stats.streakInfo.currentStreak,
            longestStreak = stats.streakInfo.longestStreak,
            streakUnitSuffix = unitSuffix,
            thirdMetricLabel = thirdLabel,
            thirdMetricValue = thirdValue,
            totalMetDays = stats.totalMetDays,
            displayedMonth = activeMonth,
            displayedMonthTitle = activeMonth.format(monthFormatter),
            canGoNextMonth = activeMonth.isBefore(currentMonth),
            today = today,
            weekStartDay = settings.weekStartDay,
            heatmapLevelsByDate = stats.heatmapLevelsByDate,
            selectedDate = editor?.date,
            dayEditorState = editor,
            recentHistory = recentHistory,
            showDeleteConfirmation = deleteDialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HabitDetailUiState(habitId = habitId),
    )

    fun onEvent(event: HabitDetailUiEvent) {
        when (event) {
            HabitDetailUiEvent.PreviousMonth -> {
                val base = uiState.value.displayedMonth
                displayedMonth.value = base.minusMonths(1)
            }
            HabitDetailUiEvent.NextMonth -> {
                val state = uiState.value
                val currentMonth = YearMonth.from(state.today)
                val candidate = state.displayedMonth.plusMonths(1)
                if (!candidate.isAfter(currentMonth)) {
                    displayedMonth.value = candidate
                }
            }
            is HabitDetailUiEvent.DayClicked -> openDayEditor(event.date)
            HabitDetailUiEvent.DismissDayEditor -> {
                dayEditorState.value = null
            }
            is HabitDetailUiEvent.DayEditorCompletedChanged -> {
                dayEditorState.update { it?.copy(isCompleted = event.completed) }
            }
            is HabitDetailUiEvent.DayEditorMinutesChanged -> {
                val digits = event.text.filter { it.isDigit() }.take(4)
                val parsed = digits.toIntOrNull()
                val error = when {
                    digits.isBlank() -> "Enter 0–1440 minutes"
                    parsed == null || parsed !in 0..1440 -> "Enter 0–1440 minutes"
                    else -> null
                }
                dayEditorState.update {
                    it?.copy(minutesText = digits, minutesError = error)
                }
            }
            is HabitDetailUiEvent.DayEditorNoteChanged -> {
                dayEditorState.update { it?.copy(note = event.note) }
            }
            HabitDetailUiEvent.SaveDayEditor -> saveDayEditor()
            HabitDetailUiEvent.ToggleArchive -> {
                val habit = latestHabit ?: return
                viewModelScope.launch {
                    habitRepository.setHabitArchived(habit.id, !habit.archived)
                    reminderScheduler.reconcileAllReminders()
                }
            }
            HabitDetailUiEvent.RequestDelete -> {
                showDeleteDialog.value = true
            }
            HabitDetailUiEvent.DismissDelete -> {
                showDeleteDialog.value = false
            }
            HabitDetailUiEvent.ConfirmDelete -> {
                showDeleteDialog.value = false
                viewModelScope.launch {
                    habitRepository.deleteHabit(habitId)
                    reminderScheduler.reconcileAllReminders()
                    _deletedEvents.tryEmit(Unit)
                }
            }
        }
    }

    private fun openDayEditor(date: LocalDate) {
        val habit = latestHabit ?: return
        val epochDay = date.toEpochDay()
        val existing = latestCompletions.firstOrNull { it.epochDay == epochDay }
        val isCheck = habit.type == HabitType.CHECK
        dayEditorState.value = DayEditorState(
            date = date,
            formattedDate = date.format(dayFormatter),
            isCheckHabit = isCheck,
            dailyGoalMinutes = habit.dailyGoalMinutes,
            isCompleted = existing != null && habit.isMetByValue(existing.value),
            minutesText = (existing?.value ?: 0).toString(),
            note = existing?.note.orEmpty(),
        )
    }

    private fun saveDayEditor() {
        val editor = dayEditorState.value ?: return
        val habit = latestHabit ?: return

        viewModelScope.launch {
            val epochDay = editor.date.toEpochDay()
            val trimmedNote = editor.note.trim().takeIf { it.isNotEmpty() }

            if (editor.isCheckHabit) {
                if (editor.isCompleted) {
                    habitRepository.upsertCompletion(
                        habitId = habit.id,
                        epochDay = epochDay,
                        value = 1,
                        note = trimmedNote,
                    )
                } else if (trimmedNote != null) {
                    habitRepository.upsertCompletion(
                        habitId = habit.id,
                        epochDay = epochDay,
                        value = 0,
                        note = trimmedNote,
                    )
                } else {
                    habitRepository.deleteCompletion(habit.id, epochDay)
                }
            } else {
                val minutes = editor.minutesText.toIntOrNull()
                if (minutes == null || minutes !in 0..1440) {
                    dayEditorState.update { it?.copy(minutesError = "Enter 0–1440 minutes") }
                    return@launch
                }
                logTimedStudyUseCase.setMinutes(
                    habitId = habit.id,
                    totalMinutes = minutes,
                    targetDate = editor.date,
                    note = trimmedNote,
                )
            }
            dayEditorState.value = null
        }
    }

    private fun formatTotalMinutes(totalMinutes: Long): String {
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
