package com.morphic.habittracker.ui.screens.editor

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.navigation.HabitEditorRoute
import com.morphic.habittracker.notifications.openAppNotificationSettings
import com.morphic.habittracker.ui.theme.HabitIcons
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val GOAL_MINUTE_PRESETS = listOf(15, 30, 45, 60, 90)

@Composable
fun HabitEditorRoute(
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    viewModel: HabitEditorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onEvent(HabitEditorUiEvent.PermissionResult(granted))
    }

    LaunchedEffect(viewModel) {
        viewModel.savedEvents.collect { savedHabitId ->
            onSaved(savedHabitId)
        }
    }

    HabitEditorScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        onClose = onBack,
        onAddReminderClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    viewModel.onEvent(HabitEditorUiEvent.OpenAddReminderPicker)
                } else {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                viewModel.onEvent(HabitEditorUiEvent.OpenAddReminderPicker)
            }
        },
        onOpenNotificationSettings = { openAppNotificationSettings(context) },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditorScreen(
    state: HabitEditorUiState,
    onEvent: (HabitEditorUiEvent) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onAddReminderClick: () -> Unit = { onEvent(HabitEditorUiEvent.OpenAddReminderPicker) },
    onOpenNotificationSettings: () -> Unit = {},
) {
    val activeSwatch = HabitSwatches.fromArgb(state.colorArgb)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close editor",
                        )
                    }
                },
                title = {
                    Text(
                        text = if (state.isEditMode) "Edit Habit" else "New Habit",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                actions = {
                    TextButton(
                        onClick = { onEvent(HabitEditorUiEvent.SaveClicked) },
                        enabled = !state.isSaving && !state.isLoading,
                    ) {
                        Text(
                            text = if (state.isSaving) "Saving…" else "Save",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = MorphicTokens.ScreenHorizontalPadding,
                vertical = 12.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "identity") {
                EditorSectionCard(title = "IDENTITY") {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = { onEvent(HabitEditorUiEvent.NameChanged(it)) },
                        label = { Text("Habit name") },
                        placeholder = { Text("e.g., DSA Practice or Read 20 pages") },
                        singleLine = true,
                        isError = state.nameError != null,
                        supportingText = state.nameError?.let { error -> { Text(error) } },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Color",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ColorSwatchRow(
                        selectedArgb = state.colorArgb,
                        onSelect = { onEvent(HabitEditorUiEvent.ColorSelected(it)) },
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Icon",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    IconPickerGrid(
                        selectedKey = state.iconKey,
                        accentColor = activeSwatch.color,
                        onSelect = { onEvent(HabitEditorUiEvent.IconSelected(it)) },
                    )
                }
            }

            item(key = "type") {
                EditorSectionCard(title = "HABIT TYPE") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = state.type == HabitType.CHECK,
                            onClick = { onEvent(HabitEditorUiEvent.TypeChanged(HabitType.CHECK)) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        ) {
                            Text("Check-off")
                        }
                        SegmentedButton(
                            selected = state.type == HabitType.TIMED,
                            onClick = { onEvent(HabitEditorUiEvent.TypeChanged(HabitType.TIMED)) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        ) {
                            Text("Timed Study")
                        }
                    }

                    AnimatedVisibility(visible = state.type == HabitType.TIMED) {
                        Column(
                            modifier = Modifier.padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Daily Goal (minutes)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FilledTonalIconButton(
                                    onClick = { onEvent(HabitEditorUiEvent.DailyGoalAdjusted(-5)) },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease goal by 5 minutes",
                                    )
                                }

                                OutlinedTextField(
                                    value = state.dailyGoalMinutesText,
                                    onValueChange = { onEvent(HabitEditorUiEvent.DailyGoalChanged(it)) },
                                    suffix = { Text("min") },
                                    singleLine = true,
                                    isError = state.dailyGoalError != null,
                                    supportingText = state.dailyGoalError?.let { error -> { Text(error) } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = MaterialTheme.typography.titleMedium.withTabularNumerals(),
                                    modifier = Modifier.weight(1f),
                                )

                                FilledTonalIconButton(
                                    onClick = { onEvent(HabitEditorUiEvent.DailyGoalAdjusted(5)) },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase goal by 5 minutes",
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val currentMinutes = state.dailyGoalMinutesText.toIntOrNull()
                                GOAL_MINUTE_PRESETS.forEach { preset ->
                                    FilterChip(
                                        selected = currentMinutes == preset,
                                        onClick = {
                                            onEvent(HabitEditorUiEvent.DailyGoalChanged(preset.toString()))
                                        },
                                        label = {
                                            Text(
                                                text = "${preset}m",
                                                style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                                            )
                                        },
                                        shape = MorphicTokens.ChipShape,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "schedule") {
                EditorSectionCard(title = "SCHEDULE") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = state.scheduleType == ScheduleType.DAILY,
                            onClick = { onEvent(HabitEditorUiEvent.ScheduleTypeChanged(ScheduleType.DAILY)) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        ) {
                            Text("Daily")
                        }
                        SegmentedButton(
                            selected = state.scheduleType == ScheduleType.WEEKDAYS,
                            onClick = { onEvent(HabitEditorUiEvent.ScheduleTypeChanged(ScheduleType.WEEKDAYS)) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        ) {
                            Text("Days")
                        }
                        SegmentedButton(
                            selected = state.scheduleType == ScheduleType.WEEKLY_TARGET,
                            onClick = { onEvent(HabitEditorUiEvent.ScheduleTypeChanged(ScheduleType.WEEKLY_TARGET)) },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        ) {
                            Text("Weekly")
                        }
                    }

                    AnimatedVisibility(visible = state.scheduleType == ScheduleType.WEEKDAYS) {
                        Column(
                            modifier = Modifier.padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            WeekdayChipsRow(
                                weekStartDay = state.weekStartDay,
                                selectedDays = state.selectedWeekdays,
                                accentColor = activeSwatch.color,
                                onToggleDay = { onEvent(HabitEditorUiEvent.WeekdayToggled(it)) },
                            )
                            if (state.weekdaysError != null) {
                                Text(
                                    text = state.weekdaysError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = state.scheduleType == ScheduleType.WEEKLY_TARGET) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            FilledTonalIconButton(
                                onClick = { onEvent(HabitEditorUiEvent.WeeklyTargetAdjusted(-1)) },
                                enabled = state.weeklyTarget > 1,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease weekly target",
                                )
                            }

                            Text(
                                text = "${state.weeklyTarget} days / week",
                                style = MaterialTheme.typography.titleMedium.withTabularNumerals(),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            FilledTonalIconButton(
                                onClick = { onEvent(HabitEditorUiEvent.WeeklyTargetAdjusted(1)) },
                                enabled = state.weeklyTarget < 7,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase weekly target",
                                )
                            }
                        }
                    }
                }
            }

            item(key = "reminders") {
                EditorSectionCard(title = "REMINDERS") {
                    if (state.reminders.isEmpty()) {
                        Text(
                            text = "No reminders configured yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.reminders.forEach { reminder ->
                                ReminderRow(
                                    item = reminder,
                                    onToggle = { enabled ->
                                        onEvent(HabitEditorUiEvent.ToggleReminder(reminder.localKey, enabled))
                                    },
                                    onDelete = {
                                        onEvent(HabitEditorUiEvent.DeleteReminder(reminder.localKey))
                                    },
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (state.showPermissionDeniedBanner) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Notifications are blocked. Allow them in settings to receive reminders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = onOpenNotificationSettings) {
                                    Text("Open Settings")
                                }
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = onAddReminderClick,
                        shape = MorphicTokens.PillShape,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Reminder")
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (state.showTimePicker) {
        ReminderTimePickerDialog(
            onDismiss = { onEvent(HabitEditorUiEvent.DismissReminderPicker) },
            onConfirm = { hour, minute ->
                onEvent(HabitEditorUiEvent.AddReminder(hour, minute))
            },
        )
    }
}

@Composable
private fun EditorSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MorphicTokens.CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
    ) {
        Column(modifier = Modifier.padding(MorphicTokens.CardInnerPadding)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ColorSwatchRow(
    selectedArgb: Long,
    onSelect: (Long) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HabitSwatches.all.forEach { swatch ->
            val selected = swatch.colorArgb == selectedArgb
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.RadioButton,
                        onClick = { onSelect(swatch.colorArgb) },
                    )
                    .semantics {
                        contentDescription = "${swatch.label} color"
                        stateDescription = if (selected) "Selected" else "Not selected"
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(swatch.color)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    width = 2.5.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape,
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = swatch.onAccent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconPickerGrid(
    selectedKey: String,
    accentColor: Color,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HabitIcons.all.forEach { option ->
            val selected = option.key == selectedKey
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .semantics {
                        contentDescription = "${option.label} icon"
                        stateDescription = if (selected) "Selected" else "Not selected"
                    },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) {
                    accentColor.copy(alpha = 0.16f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                border = if (selected) BorderStroke(1.5.dp, accentColor) else null,
                onClick = { onSelect(option.key) },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = option.vector,
                        contentDescription = null,
                        tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekdayChipsRow(
    weekStartDay: DayOfWeek,
    selectedDays: Set<DayOfWeek>,
    accentColor: Color,
    onToggleDay: (DayOfWeek) -> Unit,
) {
    val orderedDays = remember(weekStartDay) {
        List(7) { offset ->
            DayOfWeek.of(((weekStartDay.value - 1 + offset) % 7) + 1)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        orderedDays.forEach { day ->
            val selected = day in selectedDays
            val shortLabel = day.getDisplayName(TextStyle.NARROW, androidx.compose.ui.text.intl.Locale.current.platformLocale)
            val fullName = day.getDisplayName(TextStyle.FULL, androidx.compose.ui.text.intl.Locale.current.platformLocale)

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) accentColor else MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    .clickable(
                        role = Role.Checkbox,
                        onClick = { onToggleDay(day) },
                    )
                    .semantics {
                        contentDescription = fullName
                        stateDescription = if (selected) "Selected" else "Not selected"
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = shortLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ReminderRow(
    item: EditorReminderItem,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val formatter = remember { DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()) }
    val formatted = remember(item.hour, item.minute) {
        LocalTime.of(item.hour, item.minute).format(formatter)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatted,
                style = MaterialTheme.typography.titleMedium.withTabularNumerals(),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = item.enabled,
                onCheckedChange = onToggle,
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete $formatted reminder",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val pickerState = rememberTimePickerState(
        initialHour = 20,
        initialMinute = 0,
        is24Hour = false,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Reminder") },
        text = {
            TimePicker(state = pickerState)
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pickerState.hour, pickerState.minute) }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Preview(name = "HabitEditor Light", showBackground = true)
@Composable
private fun HabitEditorLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        HabitEditorScreen(
            state = HabitEditorUiState(
                isLoading = false,
                name = "DSA Practice",
                type = HabitType.TIMED,
                dailyGoalMinutesText = "45",
                scheduleType = ScheduleType.WEEKDAYS,
                selectedWeekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                colorArgb = HabitSwatches.Indigo.colorArgb,
                iconKey = "code",
                reminders = listOf(
                    EditorReminderItem("1", 1L, 20, 30, true),
                ),
            ),
            onEvent = {},
            onClose = {},
        )
    }
}

@Preview(name = "HabitEditor Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun HabitEditorDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        HabitEditorScreen(
            state = HabitEditorUiState(
                isLoading = false,
                isEditMode = true,
                name = "Evening Reading",
                type = HabitType.CHECK,
                scheduleType = ScheduleType.WEEKLY_TARGET,
                weeklyTarget = 4,
                colorArgb = HabitSwatches.Teal.colorArgb,
                iconKey = "book",
            ),
            onEvent = {},
            onClose = {},
        )
    }
}
