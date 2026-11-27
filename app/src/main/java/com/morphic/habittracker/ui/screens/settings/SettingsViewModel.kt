package com.morphic.habittracker.ui.screens.settings

import android.net.Uri
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morphic.habittracker.BuildConfig
import com.morphic.habittracker.data.backup.BackupEnvelope
import com.morphic.habittracker.data.backup.BackupManager
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.notifications.NotificationHelper
import com.morphic.habittracker.notifications.ReminderScheduler
import com.morphic.habittracker.ui.components.BackupImportMode
import com.morphic.habittracker.ui.components.BackupSummary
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val backupManager: BackupManager,
    private val notificationHelper: NotificationHelper,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    private val showWeekStartDialog = MutableStateFlow(false)
    private val showRolloverDialog = MutableStateFlow(false)
    private val pendingImport = MutableStateFlow<Pair<BackupEnvelope, BackupSummary>?>(null)
    private val isBackupBusy = MutableStateFlow(false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        showWeekStartDialog,
        showRolloverDialog,
        pendingImport,
        isBackupBusy,
    ) { settings, weekDialog, rolloverDialog, pending, busy ->
        val lastBackup = settings.lastBackupEpochDay?.let { epoch ->
            LocalDate.ofEpochDay(epoch).format(dateFormatter)
        } ?: "Never backed up"

        SettingsUiState(
            themeMode = settings.themeMode,
            useDynamicColor = settings.useDynamicColor,
            showDynamicColorOption = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            weekStartDay = settings.weekStartDay,
            dayRolloverHour = settings.dayRolloverHour,
            notificationsEnabled = settings.notificationsEnabled,
            backupReminderEnabled = settings.backupReminderEnabled,
            lastBackupDisplay = lastBackup,
            appVersionName = BuildConfig.VERSION_NAME,
            showWeekStartDialog = weekDialog,
            showRolloverDialog = rolloverDialog,
            pendingImportEnvelope = pending?.first,
            pendingImportSummary = pending?.second,
            isBackupBusy = busy,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(
            showDynamicColorOption = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            appVersionName = BuildConfig.VERSION_NAME,
        ),
    )

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.ThemeModeSelected -> viewModelScope.launch {
                settingsRepository.setThemeMode(event.themeMode)
            }
            is SettingsUiEvent.DynamicColorToggled -> viewModelScope.launch {
                settingsRepository.setUseDynamicColor(event.enabled)
            }
            SettingsUiEvent.OpenWeekStartPicker -> showWeekStartDialog.value = true
            SettingsUiEvent.DismissWeekStartPicker -> showWeekStartDialog.value = false
            is SettingsUiEvent.WeekStartSelected -> {
                showWeekStartDialog.value = false
                viewModelScope.launch {
                    settingsRepository.setWeekStartDay(event.dayOfWeek)
                }
            }
            SettingsUiEvent.OpenRolloverPicker -> showRolloverDialog.value = true
            SettingsUiEvent.DismissRolloverPicker -> showRolloverDialog.value = false
            is SettingsUiEvent.RolloverHourSelected -> {
                showRolloverDialog.value = false
                viewModelScope.launch {
                    settingsRepository.setDayRolloverHour(event.hour)
                }
            }
            is SettingsUiEvent.NotificationsToggled -> viewModelScope.launch {
                settingsRepository.setNotificationsEnabled(event.enabled)
                reminderScheduler.reconcileAllReminders()
            }
            is SettingsUiEvent.BackupReminderToggled -> viewModelScope.launch {
                settingsRepository.setBackupReminderEnabled(event.enabled)
            }
            SettingsUiEvent.DismissImportPreview -> pendingImport.value = null
        }
    }

    fun canPostNotifications(): Boolean = notificationHelper.canPostNotifications()

    fun sendTestNotification(): Boolean {
        val sent = notificationHelper.sendTestNotification()
        _messages.tryEmit(
            if (sent) "Test notification sent." else "Enable notifications in system settings."
        )
        return sent
    }

    fun exportJson(uri: Uri) {
        viewModelScope.launch {
            isBackupBusy.value = true
            backupManager.exportJsonToUri(uri)
                .onSuccess { summary ->
                    _messages.tryEmit(
                        "Exported ${summary.habitCount} habits and ${summary.completionCount} logs."
                    )
                }
                .onFailure { error ->
                    _messages.tryEmit(error.message ?: "Backup export failed.")
                }
            isBackupBusy.value = false
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            isBackupBusy.value = true
            backupManager.exportCsvToUri(uri)
                .onSuccess { rowCount ->
                    _messages.tryEmit("Exported $rowCount completions to CSV.")
                }
                .onFailure { error ->
                    _messages.tryEmit(error.message ?: "CSV export failed.")
                }
            isBackupBusy.value = false
        }
    }

    fun loadImportPreview(uri: Uri) {
        viewModelScope.launch {
            isBackupBusy.value = true
            backupManager.parseBackupFromUri(uri)
                .onSuccess { parsed ->
                    pendingImport.value = parsed.envelope to parsed.summary
                }
                .onFailure { error ->
                    _messages.tryEmit(error.message ?: "Could not read backup file.")
                }
            isBackupBusy.value = false
        }
    }

    fun confirmImport(mode: BackupImportMode) {
        val envelope = pendingImport.value?.first ?: return
        pendingImport.value = null
        viewModelScope.launch {
            isBackupBusy.value = true
            backupManager.applyImport(envelope, mode)
                .onSuccess { summary ->
                    _messages.tryEmit(
                        "Restored ${summary.habitCount} habits and ${summary.completionCount} logs."
                    )
                }
                .onFailure { error ->
                    _messages.tryEmit(error.message ?: "Backup restore failed.")
                }
            isBackupBusy.value = false
        }
    }
}
