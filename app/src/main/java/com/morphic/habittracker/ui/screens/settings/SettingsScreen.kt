package com.morphic.habittracker.ui.screens.settings

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.morphic.habittracker.notifications.openAppNotificationSettings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.components.BackupImportMode
import com.morphic.habittracker.ui.components.BackupPreviewDialog
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportJson(uri)
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.loadImportPreview(uri)
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(uri)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.onEvent(SettingsUiEvent.NotificationsToggled(true))
        } else {
            viewModel.onEvent(SettingsUiEvent.NotificationsToggled(false))
            openAppNotificationSettings(context)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    SettingsScreen(
        state = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onToggleNotifications = { enabled ->
            if (!enabled) {
                viewModel.onEvent(SettingsUiEvent.NotificationsToggled(false))
            } else if (viewModel.canPostNotifications()) {
                viewModel.onEvent(SettingsUiEvent.NotificationsToggled(true))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                openAppNotificationSettings(context)
            }
        },
        onSendTestNotification = {
            if (viewModel.canPostNotifications()) {
                viewModel.sendTestNotification()
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                openAppNotificationSettings(context)
            }
        },
        onExportJson = {
            val today = LocalDate.now()
            exportJsonLauncher.launch("morphic-backup-$today.json")
        },
        onImportJson = {
            importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
        },
        onExportCsv = {
            val today = LocalDate.now()
            exportCsvLauncher.launch("morphic-history-$today.csv")
        },
        onConfirmImport = viewModel::confirmImport,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onConfirmImport: (BackupImportMode) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = MorphicTokens.ScreenHorizontalPadding,
                end = MorphicTokens.ScreenHorizontalPadding,
                top = 12.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (state.isBackupBusy) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            item(key = "appearance") {
                SettingsGroupCard(title = "APPEARANCE") {
                    Column(
                        modifier = Modifier.padding(MorphicTokens.CardInnerPadding),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = state.themeMode == mode,
                                    onClick = { onEvent(SettingsUiEvent.ThemeModeSelected(mode)) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ThemeMode.entries.size,
                                    ),
                                ) {
                                    Text(
                                        text = when (mode) {
                                            ThemeMode.SYSTEM -> "System"
                                            ThemeMode.LIGHT -> "Light"
                                            ThemeMode.DARK -> "Dark"
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (state.showDynamicColorOption) {
                        SettingsInsetDivider()
                        SettingsSwitchRow(
                            title = "Material You Dynamic Color",
                            subtitle = "Adapt Morphic accents to your wallpaper palette",
                            checked = state.useDynamicColor,
                            onCheckedChange = { onEvent(SettingsUiEvent.DynamicColorToggled(it)) },
                        )
                    }
                }
            }

            item(key = "schedule_boundary") {
                SettingsGroupCard(title = "SCHEDULE & DAY BOUNDARY") {
                    SettingsActionRow(
                        icon = Icons.Rounded.Schedule,
                        title = "Week Start Day",
                        subtitle = state.weekStartDay.getDisplayName(TextStyle.FULL, androidx.compose.ui.text.intl.Locale.current.platformLocale),
                        onClick = { onEvent(SettingsUiEvent.OpenWeekStartPicker) },
                    )
                    SettingsInsetDivider()
                    val rolloverFormatted = formatHourLabel(state.dayRolloverHour)
                    val rolloverSubtitle = if (state.dayRolloverHour == 0) {
                        "Midnight ($rolloverFormatted) — standard calendar day"
                    } else {
                        val exampleTime = formatExampleLateNight(state.dayRolloverHour)
                        "$rolloverFormatted · Study at $exampleTime counts toward yesterday"
                    }
                    SettingsActionRow(
                        icon = Icons.Rounded.Schedule,
                        title = "Day-Rollover Hour",
                        subtitle = rolloverSubtitle,
                        onClick = { onEvent(SettingsUiEvent.OpenRolloverPicker) },
                    )
                }
            }

            item(key = "notifications") {
                SettingsGroupCard(title = "NOTIFICATIONS") {
                    SettingsSwitchRow(
                        title = "Habit Reminders",
                        subtitle = "Local inexact alarms with zero network usage",
                        checked = state.notificationsEnabled,
                        onCheckedChange = onToggleNotifications,
                    )
                    SettingsInsetDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Send Test Notification",
                        subtitle = "Verify that Morphic alerts appear promptly",
                        onClick = onSendTestNotification,
                    )
                }
            }

            item(key = "backup_restore") {
                SettingsGroupCard(title = "DATA & BACKUP (LOCAL-FIRST)") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MorphicTokens.CardInnerPadding, vertical = 12.dp),
                    ) {
                        Text(
                            text = "Last backup: ${state.lastBackupDisplay}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    SettingsInsetDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Download,
                        title = "Export Backup (JSON)",
                        subtitle = "Save habits, logs, reminders, and settings via system picker",
                        onClick = onExportJson,
                    )
                    SettingsInsetDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.UploadFile,
                        title = "Import Backup (JSON)",
                        subtitle = "Preview counts and choose Merge or Replace All",
                        onClick = onImportJson,
                    )
                    SettingsInsetDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.TableChart,
                        title = "Export CSV",
                        subtitle = "Spreadsheet-ready completion log",
                        onClick = onExportCsv,
                    )
                    SettingsInsetDivider()
                    SettingsSwitchRow(
                        title = "30-Day Backup Reminder",
                        subtitle = "Show a gentle reminder if over 30 days since last export",
                        checked = state.backupReminderEnabled,
                        onCheckedChange = { onEvent(SettingsUiEvent.BackupReminderToggled(it)) },
                    )
                }
            }

            item(key = "about") {
                SettingsGroupCard(title = "ABOUT MORPHIC") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MorphicTokens.CardInnerPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Morphic v${state.appVersionName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "100% Local · Zero Network Permissions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showWeekStartDialog) {
        SingleChoiceSelectionDialog(
            title = "Week Start Day",
            options = DayOfWeek.entries,
            selected = state.weekStartDay,
            labelFor = { it.getDisplayName(TextStyle.FULL, Locale.getDefault()) },
            onSelect = { onEvent(SettingsUiEvent.WeekStartSelected(it)) },
            onDismiss = { onEvent(SettingsUiEvent.DismissWeekStartPicker) },
        )
    }

    if (state.showRolloverDialog) {
        val hours = (LogicalDateCalculator.MIN_ROLLOVER_HOUR..LogicalDateCalculator.MAX_ROLLOVER_HOUR).toList()
        SingleChoiceSelectionDialog(
            title = "Day-Rollover Hour",
            options = hours,
            selected = state.dayRolloverHour,
            labelFor = { hour ->
                val formatted = formatHourLabel(hour)
                if (hour == 0) "$formatted (Midnight)" else "$formatted (late-night study)"
            },
            onSelect = { onEvent(SettingsUiEvent.RolloverHourSelected(it)) },
            onDismiss = { onEvent(SettingsUiEvent.DismissRolloverPicker) },
        )
    }

    val previewSummary = state.pendingImportSummary
    if (state.pendingImportEnvelope != null && previewSummary != null) {
        BackupPreviewDialog(
            summary = previewSummary,
            onDismiss = { onEvent(SettingsUiEvent.DismissImportPreview) },
            onConfirmImport = onConfirmImport,
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MorphicTokens.CardShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun SettingsInsetDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = MorphicTokens.CardInnerPadding),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = MorphicTokens.CardInnerPadding, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MorphicTokens.CardInnerPadding, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun <T> SingleChoiceSelectionDialog(
    title: String,
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option == selected,
                            onClick = { onSelect(option) },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = labelFor(option),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

private fun formatHourLabel(hour: Int): String {
    val formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    return LocalTime.of(hour.coerceIn(0, 23), 0).format(formatter)
}

private fun formatExampleLateNight(rolloverHour: Int): String {
    val formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    val sampleHour = (rolloverHour - 1).coerceAtLeast(0)
    return LocalTime.of(sampleHour, 30).format(formatter)
}

@Preview(name = "SettingsScreen Light", showBackground = true)
@Composable
private fun SettingsScreenLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        SettingsScreen(
            state = SettingsUiState(
                showDynamicColorOption = true,
                dayRolloverHour = 4,
                lastBackupDisplay = "Nov 28, 2026",
            ),
            onEvent = {},
            onToggleNotifications = {},
            onSendTestNotification = {},
            onExportJson = {},
            onImportJson = {},
            onExportCsv = {},
            onConfirmImport = {},
        )
    }
}

@Preview(name = "SettingsScreen Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun SettingsScreenDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        SettingsScreen(
            state = SettingsUiState(
                themeMode = ThemeMode.DARK,
                showDynamicColorOption = true,
                dayRolloverHour = 3,
                notificationsEnabled = true,
            ),
            onEvent = {},
            onToggleNotifications = {},
            onSendTestNotification = {},
            onExportJson = {},
            onImportJson = {},
            onExportCsv = {},
            onConfirmImport = {},
        )
    }
}
