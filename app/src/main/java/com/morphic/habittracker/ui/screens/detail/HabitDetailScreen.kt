package com.morphic.habittracker.ui.screens.detail

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.components.HeatmapLegend
import com.morphic.habittracker.ui.components.MonthlyCalendarHeatmap
import com.morphic.habittracker.ui.components.MorphicEmptyState
import com.morphic.habittracker.ui.theme.HabitIcons
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HabitDetailRoute(
    onBack: () -> Unit,
    onEditHabit: (String) -> Unit,
    viewModel: HabitDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.deletedEvents.collect {
            onBack()
        }
    }

    HabitDetailScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onEditHabit = { onEditHabit(uiState.habitId) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    state: HabitDetailUiState,
    onEvent: (HabitDetailUiEvent) -> Unit,
    onBack: () -> Unit,
    onEditHabit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val swatch = HabitSwatches.fromArgb(state.colorArgb)
    val isDark = MorphicTheme.extendedColors.isDark
    val iconContainer = if (isDark) swatch.darkContainer else swatch.lightContainer
    var overflowExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                title = {
                    if (!state.habitMissing && !state.isLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(iconContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = HabitIcons.vectorFor(state.iconKey),
                                    contentDescription = null,
                                    tint = swatch.color,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = state.habitName,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    if (!state.habitMissing && !state.isLoading) {
                        IconButton(onClick = onEditHabit, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit habit",
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { overflowExpanded = true },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "More habit options",
                                )
                            }
                            DropdownMenu(
                                expanded = overflowExpanded,
                                onDismissRequest = { overflowExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (state.isArchived) "Unarchive" else "Archive") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (state.isArchived) {
                                                Icons.Rounded.Unarchive
                                            } else {
                                                Icons.Rounded.Archive
                                            },
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        overflowExpanded = false
                                        onEvent(HabitDetailUiEvent.ToggleArchive)
                                    },
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Delete",
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    onClick = {
                                        overflowExpanded = false
                                        onEvent(HabitDetailUiEvent.RequestDelete)
                                    },
                                )
                            }
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            state.habitMissing -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    MorphicEmptyState(
                        icon = Icons.Rounded.CheckCircle,
                        title = "Habit not found",
                        subtitle = "This habit may have been deleted.",
                        ctaLabel = "Go Back",
                        onCtaClick = onBack,
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        horizontal = MorphicTokens.ScreenHorizontalPadding,
                        vertical = 12.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "metrics_strip") {
                        DetailMetricsStrip(
                            currentStreak = "${state.currentStreak}${state.streakUnitSuffix}",
                            longestStreak = "${state.longestStreak}${state.streakUnitSuffix}",
                            thirdLabel = state.thirdMetricLabel,
                            thirdValue = state.thirdMetricValue,
                            isCurrentActive = state.currentStreak > 0,
                        )
                    }

                    item(key = "calendar_heatmap") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MorphicTokens.CardShape,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(MorphicTokens.CardInnerPadding),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    IconButton(
                                        onClick = { onEvent(HabitDetailUiEvent.PreviousMonth) },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronLeft,
                                            contentDescription = "Previous month",
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = state.displayedMonthTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "Tap any day to edit log or note",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onEvent(HabitDetailUiEvent.NextMonth) },
                                        enabled = state.canGoNextMonth,
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = "Next month",
                                        )
                                    }
                                }

                                MonthlyCalendarHeatmap(
                                    yearMonth = state.displayedMonth,
                                    today = state.today,
                                    weekStartDay = state.weekStartDay,
                                    levelsByDate = state.heatmapLevelsByDate,
                                    selectedDate = state.selectedDate,
                                    accentColor = swatch.color,
                                    onDayClick = { date -> onEvent(HabitDetailUiEvent.DayClicked(date)) },
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    HeatmapLegend(accentColor = swatch.color)
                                }
                            }
                        }
                    }

                    item(key = "history_header") {
                        Text(
                            text = "RECENT LOGS & NOTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    if (state.recentHistory.isEmpty()) {
                        item(key = "history_empty") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MorphicTokens.CardShape,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
                            ) {
                                Text(
                                    text = "No history logged yet. Tap any calendar day above to backfill or add a note.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(MorphicTokens.CardInnerPadding),
                                )
                            }
                        }
                    } else {
                        items(
                            items = state.recentHistory,
                            key = { it.epochDay },
                        ) { entry ->
                            HistoryLogRow(
                                item = entry,
                                accentColor = swatch.color,
                                onClick = { onEvent(HabitDetailUiEvent.DayClicked(entry.date)) },
                            )
                        }
                    }

                    item(key = "bottom_space") {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    state.dayEditorState?.let { editor ->
        DayEditorBottomSheet(
            editor = editor,
            accentColor = swatch.color,
            onAccentColor = swatch.onAccent,
            onEvent = onEvent,
        )
    }

    if (state.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { onEvent(HabitDetailUiEvent.DismissDelete) },
            title = { Text("Delete \"${state.habitName}\"?") },
            text = {
                Text("This permanently deletes the habit along with its completion history and reminders.")
            },
            confirmButton = {
                Button(
                    onClick = { onEvent(HabitDetailUiEvent.ConfirmDelete) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(HabitDetailUiEvent.DismissDelete) }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun DetailMetricsStrip(
    currentStreak: String,
    longestStreak: String,
    thirdLabel: String,
    thirdValue: String,
    isCurrentActive: Boolean,
) {
    val extended = MorphicTheme.extendedColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            modifier = Modifier.weight(1f),
            shape = MorphicTokens.CardShape,
            color = if (isCurrentActive) extended.streakAmberContainer else MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                1.dp,
                if (isCurrentActive) extended.streakAmber.copy(alpha = 0.4f) else extended.subtleBorder,
            ),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (isCurrentActive) extended.streakAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "CURRENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrentActive) {
                            extended.onStreakAmberContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                Text(
                    text = currentStreak,
                    style = MaterialTheme.typography.headlineSmall.withTabularNumerals(),
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrentActive) {
                        extended.onStreakAmberContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }

        MetricMiniCard(
            label = "LONGEST",
            value = longestStreak,
            modifier = Modifier.weight(1f),
        )
        MetricMiniCard(
            label = thirdLabel,
            value = thirdValue,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MetricMiniCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MorphicTokens.CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.withTabularNumerals(),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HistoryLogRow(
    item: HistoryNoteItem,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.formattedDate,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = item.summaryValue,
                    style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.isMet) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!item.note.isNullOrBlank()) {
                Text(
                    text = item.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayEditorBottomSheet(
    editor: DayEditorState,
    accentColor: Color,
    onAccentColor: Color,
    onEvent: (HabitDetailUiEvent) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onEvent(HabitDetailUiEvent.DismissDayEditor) },
        sheetState = sheetState,
        shape = MorphicTokens.SheetShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = editor.formattedDate,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (editor.isCheckHabit) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Completed on this day",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Switch(
                            checked = editor.isCompleted,
                            onCheckedChange = {
                                onEvent(HabitDetailUiEvent.DayEditorCompletedChanged(it))
                            },
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = editor.minutesText,
                    onValueChange = { onEvent(HabitDetailUiEvent.DayEditorMinutesChanged(it)) },
                    label = { Text("Logged minutes (goal: ${editor.dailyGoalMinutes} min)") },
                    suffix = { Text("min") },
                    singleLine = true,
                    isError = editor.minutesError != null,
                    supportingText = editor.minutesError?.let { err -> { Text(err) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.titleMedium.withTabularNumerals(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            OutlinedTextField(
                value = editor.note,
                onValueChange = { onEvent(HabitDetailUiEvent.DayEditorNoteChanged(it)) },
                label = { Text("Note (optional)") },
                placeholder = { Text("Reflections, topics covered, or blockers") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = { onEvent(HabitDetailUiEvent.SaveDayEditor) },
                enabled = editor.minutesError == null,
                shape = MorphicTokens.PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = onAccentColor,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("Save Day")
            }
        }
    }
}

private fun sampleDetailState(): HabitDetailUiState {
    val today = LocalDate.of(2026, 11, 28)
    val levels = mapOf(
        today to 4,
        today.minusDays(1) to 3,
        today.minusDays(2) to 4,
        today.minusDays(4) to 2,
        today.minusDays(5) to 4,
    )
    return HabitDetailUiState(
        isLoading = false,
        habitId = "h1",
        habitName = "DSA Practice",
        habitType = HabitType.TIMED,
        iconKey = "code",
        colorArgb = HabitSwatches.Indigo.colorArgb,
        dailyGoalMinutes = 45,
        currentStreak = 9,
        longestStreak = 14,
        streakUnitSuffix = "d",
        thirdMetricLabel = "TOTAL TIME",
        thirdMetricValue = "18h 30m",
        totalMetDays = 24,
        displayedMonth = YearMonth.of(2026, 11),
        displayedMonthTitle = "November 2026",
        canGoNextMonth = false,
        today = today,
        weekStartDay = DayOfWeek.MONDAY,
        heatmapLevelsByDate = levels,
        recentHistory = listOf(
            HistoryNoteItem(
                epochDay = today.toEpochDay(),
                date = today,
                formattedDate = "Sat, Nov 28, 2026",
                summaryValue = "50 / 45 min",
                isMet = true,
                note = "Completed Dijkstra & shortest-path drills.",
            ),
            HistoryNoteItem(
                epochDay = today.minusDays(1).toEpochDay(),
                date = today.minusDays(1),
                formattedDate = "Fri, Nov 27, 2026",
                summaryValue = "35 / 45 min",
                isMet = false,
                note = "Reviewed monotonic stack problems.",
            ),
        ),
    )
}

@Preview(name = "HabitDetail Light", showBackground = true)
@Composable
private fun HabitDetailLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        HabitDetailScreen(
            state = sampleDetailState(),
            onEvent = {},
            onBack = {},
            onEditHabit = {},
        )
    }
}

@Preview(name = "HabitDetail Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun HabitDetailDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        HabitDetailScreen(
            state = sampleDetailState(),
            onEvent = {},
            onBack = {},
            onEditHabit = {},
        )
    }
}
