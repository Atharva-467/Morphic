package com.morphic.habittracker.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.StreakUnit
import com.morphic.habittracker.domain.model.WeekdayMask
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.domain.usecase.GetTodayHabitsUseCase
import com.morphic.habittracker.domain.usecase.LogTimedStudyUseCase
import com.morphic.habittracker.domain.usecase.TodayHabitItem
import com.morphic.habittracker.domain.usecase.ToggleCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val getTodayHabitsUseCase: GetTodayHabitsUseCase,
    private val toggleCompletionUseCase: ToggleCompletionUseCase,
    private val logTimedStudyUseCase: LogTimedStudyUseCase,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val quickLogHabitId = MutableStateFlow<String?>(null)
    private val completedExpanded = MutableStateFlow(true)
    private val backupBannerDismissed = MutableStateFlow(false)
    private val notificationBannerDismissed = MutableStateFlow(false)

    private val _undoEvents = MutableSharedFlow<TodaySnackbarUndo>(extraBufferCapacity = 4)
    val undoEvents: SharedFlow<TodaySnackbarUndo> = _undoEvents.asSharedFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
    private val shortDayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())

    private val uiControlsFlow = combine(
        quickLogHabitId,
        completedExpanded,
        backupBannerDismissed,
        notificationBannerDismissed,
    ) { targetId, isCompletedExpanded, backupDismissed, notifDismissed ->
        ControlsState(targetId, isCompletedExpanded, backupDismissed, notifDismissed)
    }

    val uiState: StateFlow<TodayUiState> = combine(
        habitRepository.observeActiveHabits(),
        habitRepository.observeAllCompletions(),
        settingsRepository.settings,
        uiControlsFlow,
    ) { habits, completions, settings, controls ->
        val snapshot = getTodayHabitsUseCase(
            habits = habits,
            completions = completions,
            clock = timeProvider.clock,
            settings = settings,
        )

        val dueUiItems = snapshot.dueTodayItems.map { it.toUiItem() }
        val weeklyUiItems = snapshot.weeklyTargetItems.map { it.toUiItem() }

        val pendingDue = dueUiItems.filterNot { it.isMetToday }
        val completedDue = dueUiItems.filter { it.isMetToday }

        val allTodayItems = dueUiItems + weeklyUiItems
        val quickLogTarget = controls.quickLogTargetId?.let { targetId ->
            allTodayItems.firstOrNull { it.id == targetId }
        }

        val showBackupBanner = !controls.backupDismissed &&
            settings.backupReminderEnabled &&
            habits.isNotEmpty() &&
            settings.lastBackupEpochDay?.let { lastDay ->
                snapshot.logicalToday.toEpochDay() - lastDay >= BACKUP_REMINDER_INTERVAL_DAYS
            } ?: false

        val rolloverBadge = if (snapshot.isInRolloverWindow) {
            "Late night · Counting for ${snapshot.logicalToday.format(shortDayFormatter)}"
        } else {
            null
        }

        TodayUiState(
            isLoading = false,
            logicalToday = snapshot.logicalToday,
            formattedDate = snapshot.logicalToday.format(dateFormatter),
            isInRolloverWindow = snapshot.isInRolloverWindow,
            rolloverBadgeText = rolloverBadge,
            dueTodayItems = pendingDue,
            weeklyTargetItems = weeklyUiItems,
            completedTodayItems = completedDue,
            isCompletedSectionExpanded = controls.isCompletedExpanded,
            completedDueCount = snapshot.completedDueCount,
            totalDueCount = snapshot.totalDueCount,
            totalStudyMinutesToday = snapshot.totalStudyMinutesToday,
            hasAnyActiveHabits = habits.isNotEmpty(),
            showBackupReminderBanner = showBackupBanner,
            showNotificationBanner = false,
            notificationsEnabledInSettings = settings.notificationsEnabled,
            notificationBannerDismissed = controls.notificationDismissed,
            quickLogTarget = quickLogTarget,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(),
    )

    fun onEvent(event: TodayUiEvent) {
        when (event) {
            is TodayUiEvent.ToggleHabit -> handleToggleHabit(event.habitId)
            is TodayUiEvent.OpenQuickLog -> {
                quickLogHabitId.value = event.habitId
            }
            TodayUiEvent.DismissQuickLog -> {
                quickLogHabitId.value = null
            }
            is TodayUiEvent.SaveQuickLog -> {
                viewModelScope.launch {
                    logTimedStudyUseCase.addMinutes(
                        habitId = event.habitId,
                        minutesToAdd = event.minutesToAdd,
                        note = event.note,
                    )
                    quickLogHabitId.value = null
                }
            }
            TodayUiEvent.ToggleCompletedSection -> {
                completedExpanded.value = !completedExpanded.value
            }
            TodayUiEvent.DismissBackupBanner -> {
                backupBannerDismissed.value = true
            }
            TodayUiEvent.DismissNotificationBanner -> {
                notificationBannerDismissed.value = true
            }
        }
    }

    fun undoCompletion(undo: TodaySnackbarUndo) {
        viewModelScope.launch {
            if (undo.previousValue == null) {
                habitRepository.deleteCompletion(undo.habitId, undo.epochDay)
            } else {
                habitRepository.upsertCompletion(
                    habitId = undo.habitId,
                    epochDay = undo.epochDay,
                    value = undo.previousValue,
                    note = undo.previousNote,
                )
            }
        }
    }

    private fun handleToggleHabit(habitId: String) {
        viewModelScope.launch {
            val habit = habitRepository.getHabitById(habitId) ?: return@launch
            val settings = settingsRepository.getSettingsSnapshot()
            val logicalToday = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
            val epochDay = logicalToday.toEpochDay()
            val previous = habitRepository.getCompletion(habitId, epochDay)

            val nowMet = toggleCompletionUseCase(habitId = habitId, targetDate = logicalToday)
            if (nowMet) {
                _undoEvents.tryEmit(
                    TodaySnackbarUndo(
                        habitId = habitId,
                        habitName = habit.name,
                        epochDay = epochDay,
                        previousValue = previous?.value,
                        previousNote = previous?.note,
                    )
                )
            }
        }
    }

    private fun TodayHabitItem.toUiItem(): TodayHabitUiItem {
        val unitSuffix = if (streakInfo.unit == StreakUnit.WEEKS) "w" else "d"
        val weeklyProgress = if (habit.scheduleType == ScheduleType.WEEKLY_TARGET) {
            streakInfo.currentPeriodCompletedCount to streakInfo.currentPeriodTargetCount
        } else {
            null
        }
        return TodayHabitUiItem(
            id = habit.id,
            name = habit.name,
            type = habit.type,
            scheduleType = habit.scheduleType,
            scheduleLabel = formatScheduleLabel(habit),
            colorArgb = habit.colorArgb,
            iconKey = habit.iconKey,
            isMetToday = isMetToday,
            loggedMinutesToday = todayCompletion?.value ?: 0,
            dailyGoalMinutes = habit.dailyGoalMinutes,
            todayNote = todayCompletion?.note.orEmpty(),
            streakCount = streakInfo.currentStreak,
            streakUnitSuffix = unitSuffix,
            weeklyProgress = weeklyProgress,
        )
    }

    private fun formatScheduleLabel(habit: Habit): String = when (habit.scheduleType) {
        ScheduleType.DAILY -> "Daily"
        ScheduleType.WEEKLY_TARGET -> "${habit.weeklyTarget}x / week"
        ScheduleType.WEEKDAYS -> {
            val days = DayOfWeek.entries.filter { WeekdayMask.contains(habit.weekdayMask, it) }
            if (days.size == 7) {
                "Daily"
            } else {
                days.joinToString(", ") {
                    it.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                }
            }
        }
    }

    private data class ControlsState(
        val quickLogTargetId: String?,
        val isCompletedExpanded: Boolean,
        val backupDismissed: Boolean,
        val notificationDismissed: Boolean,
    )

    companion object {
        private const val BACKUP_REMINDER_INTERVAL_DAYS = 30L
    }
}
