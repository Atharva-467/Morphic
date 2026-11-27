package com.morphic.habittracker.ui.screens.editor

import androidx.compose.runtime.Immutable
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.ui.theme.HabitSwatches
import java.time.DayOfWeek

@Immutable
data class EditorReminderItem(
    val localKey: String,
    val persistedId: Long = 0L,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
)

@Immutable
data class HabitEditorUiState(
    val isLoading: Boolean = true,
    val isEditMode: Boolean = false,
    val habitId: String? = null,
    val name: String = "",
    val nameError: String? = null,
    val type: HabitType = HabitType.CHECK,
    val dailyGoalMinutesText: String = "30",
    val dailyGoalError: String? = null,
    val scheduleType: ScheduleType = ScheduleType.DAILY,
    val selectedWeekdays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val weekdaysError: String? = null,
    val weeklyTarget: Int = 3,
    val colorArgb: Long = HabitSwatches.Indigo.colorArgb,
    val iconKey: String = "code",
    val reminders: List<EditorReminderItem> = emptyList(),
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val showTimePicker: Boolean = false,
    val showPermissionDeniedBanner: Boolean = false,
    val isSaving: Boolean = false,
) {
    val isFormValid: Boolean
        get() {
            if (name.isBlank()) return false
            if (type == HabitType.TIMED) {
                val mins = dailyGoalMinutesText.toIntOrNull() ?: return false
                if (mins !in 1..1440) return false
            }
            if (scheduleType == ScheduleType.WEEKDAYS && selectedWeekdays.isEmpty()) return false
            return true
        }
}

sealed interface HabitEditorUiEvent {
    data class NameChanged(val value: String) : HabitEditorUiEvent
    data class TypeChanged(val type: HabitType) : HabitEditorUiEvent
    data class DailyGoalChanged(val text: String) : HabitEditorUiEvent
    data class DailyGoalAdjusted(val deltaMinutes: Int) : HabitEditorUiEvent
    data class ScheduleTypeChanged(val scheduleType: ScheduleType) : HabitEditorUiEvent
    data class WeekdayToggled(val day: DayOfWeek) : HabitEditorUiEvent
    data class WeeklyTargetAdjusted(val delta: Int) : HabitEditorUiEvent
    data class ColorSelected(val colorArgb: Long) : HabitEditorUiEvent
    data class IconSelected(val iconKey: String) : HabitEditorUiEvent
    data object OpenAddReminderPicker : HabitEditorUiEvent
    data object DismissReminderPicker : HabitEditorUiEvent
    data class PermissionResult(val granted: Boolean) : HabitEditorUiEvent
    data object DismissPermissionBanner : HabitEditorUiEvent
    data class AddReminder(val hour: Int, val minute: Int) : HabitEditorUiEvent
    data class ToggleReminder(val localKey: String, val enabled: Boolean) : HabitEditorUiEvent
    data class DeleteReminder(val localKey: String) : HabitEditorUiEvent
    data object SaveClicked : HabitEditorUiEvent
}
