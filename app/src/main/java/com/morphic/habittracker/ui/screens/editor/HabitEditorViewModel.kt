package com.morphic.habittracker.ui.screens.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ReminderTime
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.WeekdayMask
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.notifications.NotificationHelper
import com.morphic.habittracker.notifications.ReminderScheduler
import com.morphic.habittracker.ui.navigation.HabitEditorRoute
import com.morphic.habittracker.ui.theme.HabitSwatches
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class HabitEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
    private val notificationHelper: NotificationHelper,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val route: HabitEditorRoute = savedStateHandle.toRoute()
    private var existingCreatedAtEpochDay: Long? = null
    private var existingArchived: Boolean = false

    private val _uiState = MutableStateFlow(HabitEditorUiState())
    val uiState: StateFlow<HabitEditorUiState> = _uiState.asStateFlow()

    private val _savedEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val savedEvents: SharedFlow<String> = _savedEvents.asSharedFlow()

    init {
        loadInitialState()
    }

    private fun loadInitialState() {
        viewModelScope.launch {
            val settings = settingsRepository.getSettingsSnapshot()
            val editingId = route.habitId
            if (editingId == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isEditMode = false,
                        habitId = null,
                        weekStartDay = settings.weekStartDay,
                        colorArgb = HabitSwatches.Indigo.colorArgb,
                        iconKey = "code",
                    )
                }
                return@launch
            }

            val habit = habitRepository.getHabitById(editingId)
            if (habit == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isEditMode = false,
                        weekStartDay = settings.weekStartDay,
                    )
                }
                return@launch
            }

            val reminders = habitRepository.observeRemindersForHabit(editingId).first()
            existingCreatedAtEpochDay = habit.createdAtEpochDay
            existingArchived = habit.archived

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isEditMode = true,
                    habitId = habit.id,
                    name = habit.name,
                    type = habit.type,
                    dailyGoalMinutesText = if (habit.type == HabitType.TIMED) {
                        habit.dailyGoalMinutes.toString()
                    } else {
                        "30"
                    },
                    scheduleType = habit.scheduleType,
                    selectedWeekdays = WeekdayMask.toDays(habit.weekdayMask).ifEmpty {
                        DayOfWeek.entries.toSet()
                    },
                    weeklyTarget = habit.weeklyTarget,
                    colorArgb = habit.colorArgb,
                    iconKey = habit.iconKey,
                    reminders = reminders.map { reminder ->
                        EditorReminderItem(
                            localKey = "db_${reminder.id}",
                            persistedId = reminder.id,
                            hour = reminder.hour,
                            minute = reminder.minute,
                            enabled = reminder.enabled,
                        )
                    },
                    weekStartDay = settings.weekStartDay,
                )
            }
        }
    }

    fun onEvent(event: HabitEditorUiEvent) {
        when (event) {
            is HabitEditorUiEvent.NameChanged -> {
                _uiState.update {
                    it.copy(
                        name = event.value.take(60),
                        nameError = if (event.value.isBlank()) "Enter a habit name" else null,
                    )
                }
            }
            is HabitEditorUiEvent.TypeChanged -> {
                _uiState.update {
                    it.copy(
                        type = event.type,
                        dailyGoalError = if (event.type == HabitType.CHECK) null else validateGoal(it.dailyGoalMinutesText),
                    )
                }
            }
            is HabitEditorUiEvent.DailyGoalChanged -> {
                val filtered = event.text.filter { ch -> ch.isDigit() }.take(4)
                _uiState.update {
                    it.copy(
                        dailyGoalMinutesText = filtered,
                        dailyGoalError = validateGoal(filtered),
                    )
                }
            }
            is HabitEditorUiEvent.DailyGoalAdjusted -> {
                val current = _uiState.value.dailyGoalMinutesText.toIntOrNull() ?: 30
                val next = (current + event.deltaMinutes).coerceIn(5, 1440)
                _uiState.update {
                    it.copy(
                        dailyGoalMinutesText = next.toString(),
                        dailyGoalError = null,
                    )
                }
            }
            is HabitEditorUiEvent.ScheduleTypeChanged -> {
                _uiState.update {
                    it.copy(
                        scheduleType = event.scheduleType,
                        weekdaysError = if (event.scheduleType == ScheduleType.WEEKDAYS && it.selectedWeekdays.isEmpty()) {
                            "Select at least one day"
                        } else {
                            null
                        },
                    )
                }
            }
            is HabitEditorUiEvent.WeekdayToggled -> {
                _uiState.update { state ->
                    val next = state.selectedWeekdays.toMutableSet()
                    if (!next.add(event.day)) {
                        next.remove(event.day)
                    }
                    state.copy(
                        selectedWeekdays = next,
                        weekdaysError = if (next.isEmpty()) "Select at least one day" else null,
                    )
                }
            }
            is HabitEditorUiEvent.WeeklyTargetAdjusted -> {
                _uiState.update { state ->
                    val next = (state.weeklyTarget + event.delta).coerceIn(1, 7)
                    state.copy(weeklyTarget = next)
                }
            }
            is HabitEditorUiEvent.ColorSelected -> {
                _uiState.update { it.copy(colorArgb = event.colorArgb) }
            }
            is HabitEditorUiEvent.IconSelected -> {
                _uiState.update { it.copy(iconKey = event.iconKey) }
            }
            HabitEditorUiEvent.OpenAddReminderPicker -> {
                _uiState.update { it.copy(showTimePicker = true) }
            }
            HabitEditorUiEvent.DismissReminderPicker -> {
                _uiState.update { it.copy(showTimePicker = false) }
            }
            is HabitEditorUiEvent.PermissionResult -> {
                if (event.granted) {
                    viewModelScope.launch {
                        settingsRepository.setNotificationsEnabled(true)
                    }
                    _uiState.update {
                        it.copy(showTimePicker = true, showPermissionDeniedBanner = false)
                    }
                } else {
                    _uiState.update {
                        it.copy(showTimePicker = true, showPermissionDeniedBanner = true)
                    }
                }
            }
            HabitEditorUiEvent.DismissPermissionBanner -> {
                _uiState.update { it.copy(showPermissionDeniedBanner = false) }
            }
            is HabitEditorUiEvent.AddReminder -> {
                _uiState.update { state ->
                    val duplicate = state.reminders.any {
                        it.hour == event.hour && it.minute == event.minute
                    }
                    if (duplicate) {
                        state.copy(showTimePicker = false)
                    } else {
                        val added = EditorReminderItem(
                            localKey = UUID.randomUUID().toString(),
                            persistedId = 0L,
                            hour = event.hour,
                            minute = event.minute,
                            enabled = true,
                        )
                        state.copy(
                            reminders = (state.reminders + added)
                                .sortedWith(compareBy({ it.hour }, { it.minute })),
                            showTimePicker = false,
                        )
                    }
                }
            }
            is HabitEditorUiEvent.ToggleReminder -> {
                _uiState.update { state ->
                    state.copy(
                        reminders = state.reminders.map { item ->
                            if (item.localKey == event.localKey) {
                                item.copy(enabled = event.enabled)
                            } else {
                                item
                            }
                        }
                    )
                }
            }
            is HabitEditorUiEvent.DeleteReminder -> {
                _uiState.update { state ->
                    state.copy(
                        reminders = state.reminders.filterNot { it.localKey == event.localKey }
                    )
                }
            }
            HabitEditorUiEvent.SaveClicked -> submit()
        }
    }

    private fun validateGoal(text: String): String? {
        val parsed = text.toIntOrNull()
        return when {
            text.isBlank() -> "Enter daily goal in minutes"
            parsed == null || parsed !in 1..1440 -> "Enter 1–1440 minutes"
            else -> null
        }
    }

    private fun submit() {
        val current = _uiState.value
        if (current.isSaving) return

        val nameError = if (current.name.isBlank()) "Enter a habit name" else null
        val goalError = if (current.type == HabitType.TIMED) {
            validateGoal(current.dailyGoalMinutesText)
        } else {
            null
        }
        val weekdaysError = if (current.scheduleType == ScheduleType.WEEKDAYS && current.selectedWeekdays.isEmpty()) {
            "Select at least one day"
        } else {
            null
        }

        if (nameError != null || goalError != null || weekdaysError != null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    dailyGoalError = goalError,
                    weekdaysError = weekdaysError,
                )
            }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val settings = settingsRepository.getSettingsSnapshot()
            val habitId = current.habitId ?: UUID.randomUUID().toString()
            val createdEpochDay = existingCreatedAtEpochDay
                ?: LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour).toEpochDay()

            val goalMinutes = if (current.type == HabitType.TIMED) {
                current.dailyGoalMinutesText.toInt()
            } else {
                1
            }

            val weekdayMask = when (current.scheduleType) {
                ScheduleType.DAILY,
                ScheduleType.WEEKLY_TARGET -> WeekdayMask.ALL_DAYS
                ScheduleType.WEEKDAYS -> WeekdayMask.fromDays(current.selectedWeekdays)
            }

            val habit = Habit(
                id = habitId,
                name = current.name.trim(),
                type = current.type,
                colorArgb = current.colorArgb,
                iconKey = current.iconKey,
                scheduleType = current.scheduleType,
                weekdayMask = weekdayMask,
                weeklyTarget = current.weeklyTarget,
                dailyGoalMinutes = goalMinutes,
                archived = existingArchived,
                createdAtEpochDay = createdEpochDay,
            )

            val reminders = current.reminders.map { item ->
                ReminderTime(
                    id = item.persistedId,
                    habitId = habitId,
                    hour = item.hour,
                    minute = item.minute,
                    enabled = item.enabled,
                )
            }

            habitRepository.saveHabitWithReminders(habit, reminders)
            if (reminders.any { it.enabled } && notificationHelper.canPostNotifications()) {
                settingsRepository.setNotificationsEnabled(true)
            }
            reminderScheduler.reconcileAllReminders()
            _uiState.update { it.copy(isSaving = false) }
            _savedEvents.tryEmit(habitId)
        }
    }
}
