package com.morphic.habittracker.ui.screens.settings

import androidx.compose.runtime.Immutable
import com.morphic.habittracker.data.backup.BackupEnvelope
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.components.BackupSummary
import java.time.DayOfWeek

@Immutable
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val showDynamicColorOption: Boolean = false,
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val dayRolloverHour: Int = 0,
    val notificationsEnabled: Boolean = false,
    val backupReminderEnabled: Boolean = true,
    val lastBackupDisplay: String = "Never backed up",
    val appVersionName: String = "1.0.0",
    val showWeekStartDialog: Boolean = false,
    val showRolloverDialog: Boolean = false,
    val pendingImportEnvelope: BackupEnvelope? = null,
    val pendingImportSummary: BackupSummary? = null,
    val isBackupBusy: Boolean = false,
)

sealed interface SettingsUiEvent {
    data class ThemeModeSelected(val themeMode: ThemeMode) : SettingsUiEvent
    data class DynamicColorToggled(val enabled: Boolean) : SettingsUiEvent
    data object OpenWeekStartPicker : SettingsUiEvent
    data object DismissWeekStartPicker : SettingsUiEvent
    data class WeekStartSelected(val dayOfWeek: DayOfWeek) : SettingsUiEvent
    data object OpenRolloverPicker : SettingsUiEvent
    data object DismissRolloverPicker : SettingsUiEvent
    data class RolloverHourSelected(val hour: Int) : SettingsUiEvent
    data class NotificationsToggled(val enabled: Boolean) : SettingsUiEvent
    data class BackupReminderToggled(val enabled: Boolean) : SettingsUiEvent
    data object DismissImportPreview : SettingsUiEvent
}
