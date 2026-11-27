package com.morphic.habittracker.ui.screens.today

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.components.CheckHabitCard
import com.morphic.habittracker.ui.components.MorphicEmptyState
import com.morphic.habittracker.ui.components.MorphicProgressRing
import com.morphic.habittracker.ui.components.QuickLogMinutesSheet
import com.morphic.habittracker.ui.components.TimedHabitCard
import com.morphic.habittracker.notifications.openAppNotificationSettings
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals
import java.time.LocalDate

@Composable
fun TodayRoute(
    onCreateHabit: () -> Unit,
    onHabitClick: (String) -> Unit,
    onStartTimer: (String) -> Unit,
    onOpenSettingsBackup: () -> Unit,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var systemNotificationsAllowed by remember { mutableStateOf(hasNotificationPermission(context)) }

    LifecycleResumeEffect(context) {
        systemNotificationsAllowed = hasNotificationPermission(context)
        onPauseOrDispose {}
    }

    LaunchedEffect(viewModel) {
        viewModel.undoEvents.collect { undo ->
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Completed \"${undo.habitName}\"",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoCompletion(undo)
            }
        }
    }

    val effectiveState = uiState.copy(
        showNotificationBanner = uiState.notificationsEnabledInSettings &&
            !systemNotificationsAllowed &&
            !uiState.notificationBannerDismissed,
    )

    TodayScreen(
        state = effectiveState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onCreateHabit = onCreateHabit,
        onHabitClick = onHabitClick,
        onStartTimer = onStartTimer,
        onOpenSettingsBackup = onOpenSettingsBackup,
        onOpenNotificationSettings = { openAppNotificationSettings(context) },
    )

    uiState.quickLogTarget?.let { target ->
        QuickLogMinutesSheet(
            habitTitle = target.name,
            currentMinutesToday = target.loggedMinutesToday,
            dailyGoalMinutes = target.dailyGoalMinutes,
            accentColorArgb = target.colorArgb,
            initialNote = target.todayNote,
            onDismiss = { viewModel.onEvent(TodayUiEvent.DismissQuickLog) },
            onSave = { minutes, note ->
                viewModel.onEvent(TodayUiEvent.SaveQuickLog(target.id, minutes, note))
            },
        )
    }
}

@Composable
fun TodayScreen(
    state: TodayUiState,
    onEvent: (TodayUiEvent) -> Unit,
    onCreateHabit: () -> Unit,
    onHabitClick: (String) -> Unit,
    onStartTimer: (String) -> Unit,
    onOpenSettingsBackup: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenNotificationSettings: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val listState = rememberLazyListState()
    val isFabExpanded by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 40
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (state.hasAnyActiveHabits) {
                ExtendedFloatingActionButton(
                    onClick = onCreateHabit,
                    expanded = isFabExpanded,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "New Habit",
                        )
                    },
                    text = { Text("New Habit") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            }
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
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = MorphicTokens.ScreenHorizontalPadding,
                end = MorphicTokens.ScreenHorizontalPadding,
                top = 12.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(MorphicTokens.CardVerticalSpacing),
        ) {
            item(key = "header", contentType = "header") {
                TodayTopHeader(
                    formattedDate = state.formattedDate,
                    rolloverBadgeText = state.rolloverBadgeText,
                )
            }

            if (!state.hasAnyActiveHabits) {
                item(key = "empty_habits", contentType = "empty") {
                    MorphicEmptyState(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Build your first rhythm",
                        subtitle = "Start with one small daily check-in or focused study block.",
                        ctaLabel = "Create First Habit",
                        onCtaClick = onCreateHabit,
                        modifier = Modifier.padding(top = 32.dp),
                    )
                }
            } else {
                item(key = "hero_summary", contentType = "hero") {
                    TodaySummaryHeroCard(
                        completedCount = state.completedDueCount,
                        totalCount = state.totalDueCount,
                        progressFraction = state.dailyProgressFraction,
                        totalStudyMinutesToday = state.totalStudyMinutesToday,
                    )
                }

                if (state.showBackupReminderBanner) {
                    item(key = "backup_banner", contentType = "banner") {
                        BackupReminderBanner(
                            onBackupClick = onOpenSettingsBackup,
                            onDismiss = { onEvent(TodayUiEvent.DismissBackupBanner) },
                        )
                    }
                }

                if (state.showNotificationBanner) {
                    item(key = "notification_banner", contentType = "banner") {
                        NotificationPermissionBanner(
                            onOpenSettings = onOpenNotificationSettings,
                            onDismiss = { onEvent(TodayUiEvent.DismissNotificationBanner) },
                        )
                    }
                }

                if (state.dueTodayItems.isEmpty() && state.completedTodayItems.isEmpty() && state.weeklyTargetItems.isEmpty()) {
                    item(key = "rest_day", contentType = "empty") {
                        MorphicEmptyState(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "Rest day — nothing due today",
                            subtitle = "Your scheduled weekday streaks stay intact while you recharge.",
                            ctaLabel = "Add Habit",
                            onCtaClick = onCreateHabit,
                        )
                    }
                }

                if (state.dueTodayItems.isNotEmpty()) {
                    item(key = "section_due", contentType = "section_header") {
                        SectionHeader(title = "DUE TODAY")
                    }
                    items(
                        items = state.dueTodayItems,
                        key = { it.id },
                        contentType = { it.type },
                    ) { item ->
                        HabitListItem(
                            item = item,
                            onToggle = { onEvent(TodayUiEvent.ToggleHabit(item.id)) },
                            onQuickLog = { onEvent(TodayUiEvent.OpenQuickLog(item.id)) },
                            onStartTimer = { onStartTimer(item.id) },
                            onClick = { onHabitClick(item.id) },
                        )
                    }
                }

                if (state.weeklyTargetItems.isNotEmpty()) {
                    item(key = "section_weekly", contentType = "section_header") {
                        SectionHeader(title = "WEEKLY GOALS")
                    }
                    items(
                        items = state.weeklyTargetItems,
                        key = { "weekly_${it.id}" },
                        contentType = { it.type },
                    ) { item ->
                        HabitListItem(
                            item = item,
                            onToggle = { onEvent(TodayUiEvent.ToggleHabit(item.id)) },
                            onQuickLog = { onEvent(TodayUiEvent.OpenQuickLog(item.id)) },
                            onStartTimer = { onStartTimer(item.id) },
                            onClick = { onHabitClick(item.id) },
                        )
                    }
                }

                if (state.completedTodayItems.isNotEmpty()) {
                    item(key = "section_completed", contentType = "section_toggle") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEvent(TodayUiEvent.ToggleCompletedSection) }
                                .padding(top = 6.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "COMPLETED TODAY (${state.completedTodayItems.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Icon(
                                imageVector = if (state.isCompletedSectionExpanded) {
                                    Icons.Rounded.ExpandLess
                                } else {
                                    Icons.Rounded.ExpandMore
                                },
                                contentDescription = if (state.isCompletedSectionExpanded) {
                                    "Collapse completed habits"
                                } else {
                                    "Expand completed habits"
                                },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    if (state.isCompletedSectionExpanded) {
                        items(
                            items = state.completedTodayItems,
                            key = { "done_${it.id}" },
                            contentType = { it.type },
                        ) { item ->
                            HabitListItem(
                                item = item,
                                onToggle = { onEvent(TodayUiEvent.ToggleHabit(item.id)) },
                                onQuickLog = { onEvent(TodayUiEvent.OpenQuickLog(item.id)) },
                                onStartTimer = { onStartTimer(item.id) },
                                onClick = { onHabitClick(item.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayTopHeader(
    formattedDate: String,
    rolloverBadgeText: String?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(
                    text = "Morphic",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = rolloverBadgeText != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                if (rolloverBadgeText != null) {
                    Surface(
                        shape = MorphicTokens.PillShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = rolloverBadgeText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodaySummaryHeroCard(
    completedCount: Int,
    totalCount: Int,
    progressFraction: Float,
    totalStudyMinutesToday: Int,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MorphicTokens.HeroCardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MorphicTokens.HeroCardInnerPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "TODAY'S FOCUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (totalCount == 0) {
                        "Weekly goals active"
                    } else {
                        "$completedCount of $totalCount completed"
                    },
                    style = MaterialTheme.typography.headlineSmall.withTabularNumerals(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${formatStudyMinutes(totalStudyMinutesToday)} studied today",
                    style = MaterialTheme.typography.bodyMedium.withTabularNumerals(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            val centerText = if (totalCount == 0) "—" else "$completedCount/$totalCount"
            MorphicProgressRing(
                progress = progressFraction,
                centerLabel = centerText,
                subtitleLabel = "DONE",
                size = 84.dp,
                strokeWidth = 8.dp,
                accessibilityLabel = "Daily habit completion $completedCount of $totalCount",
            )
        }
    }
}

@Composable
private fun BackupReminderBanner(
    onBackupClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MorphicTokens.CardShape,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Backup,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Backup recommended",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                Text(
                    text = "Over 30 days since your last local export.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                )
            }
            TextButton(onClick = onBackupClick) {
                Text("Export")
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss backup reminder",
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun NotificationPermissionBanner(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MorphicTokens.CardShape,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Notifications paused",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = "Allow notifications so habit reminders can appear.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
            }
            TextButton(onClick = onOpenSettings) {
                Text("Open Settings")
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss notification banner",
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private fun hasNotificationPermission(context: Context): Boolean {
    val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
    return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun HabitListItem(
    item: TodayHabitUiItem,
    onToggle: () -> Unit,
    onQuickLog: () -> Unit,
    onStartTimer: () -> Unit,
    onClick: () -> Unit,
) {
    when (item.type) {
        HabitType.CHECK -> CheckHabitCard(
            title = item.name,
            subtitle = item.scheduleLabel,
            iconKey = item.iconKey,
            colorArgb = item.colorArgb,
            isCompleted = item.isMetToday,
            streakCount = item.streakCount,
            streakUnit = item.streakUnitSuffix,
            onToggle = onToggle,
            onClick = onClick,
            weeklyProgress = item.weeklyProgress,
        )
        HabitType.TIMED -> TimedHabitCard(
            title = item.name,
            loggedMinutes = item.loggedMinutesToday,
            goalMinutes = item.dailyGoalMinutes,
            iconKey = item.iconKey,
            colorArgb = item.colorArgb,
            streakCount = item.streakCount,
            streakUnit = item.streakUnitSuffix,
            onQuickLogClick = onQuickLog,
            onStartTimerClick = onStartTimer,
            onClick = onClick,
            weeklyProgress = item.weeklyProgress,
        )
    }
}

private fun formatStudyMinutes(totalMinutes: Int): String {
    if (totalMinutes <= 0) return "0m"
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60
    return when {
        hours == 0 -> "${mins}m"
        mins == 0 -> "${hours}h"
        else -> "${hours}h ${mins}m"
    }
}

private fun sampleTodayState(empty: Boolean = false): TodayUiState {
    if (empty) {
        return TodayUiState(
            isLoading = false,
            logicalToday = LocalDate.of(2026, 11, 28),
            formattedDate = "Sat, Nov 28",
            hasAnyActiveHabits = false,
        )
    }
    return TodayUiState(
        isLoading = false,
        logicalToday = LocalDate.of(2026, 11, 28),
        formattedDate = "Sat, Nov 28",
        isInRolloverWindow = true,
        rolloverBadgeText = "Late night · Counting for Fri",
        dueTodayItems = listOf(
            TodayHabitUiItem(
                id = "h1",
                name = "DSA Practice",
                type = HabitType.TIMED,
                scheduleType = ScheduleType.DAILY,
                scheduleLabel = "Daily",
                colorArgb = HabitSwatches.Indigo.colorArgb,
                iconKey = "code",
                isMetToday = false,
                loggedMinutesToday = 25,
                dailyGoalMinutes = 45,
                todayNote = "",
                streakCount = 9,
                streakUnitSuffix = "d",
                weeklyProgress = null,
            ),
            TodayHabitUiItem(
                id = "h2",
                name = "Read 20 pages",
                type = HabitType.CHECK,
                scheduleType = ScheduleType.DAILY,
                scheduleLabel = "Daily",
                colorArgb = HabitSwatches.Teal.colorArgb,
                iconKey = "book",
                isMetToday = false,
                loggedMinutesToday = 0,
                dailyGoalMinutes = 1,
                todayNote = "",
                streakCount = 12,
                streakUnitSuffix = "d",
                weeklyProgress = null,
            ),
        ),
        weeklyTargetItems = listOf(
            TodayHabitUiItem(
                id = "h3",
                name = "Morning Run",
                type = HabitType.CHECK,
                scheduleType = ScheduleType.WEEKLY_TARGET,
                scheduleLabel = "3x / week",
                colorArgb = HabitSwatches.Coral.colorArgb,
                iconKey = "run",
                isMetToday = false,
                loggedMinutesToday = 0,
                dailyGoalMinutes = 1,
                todayNote = "",
                streakCount = 4,
                streakUnitSuffix = "w",
                weeklyProgress = 2 to 3,
            ),
        ),
        completedTodayItems = listOf(
            TodayHabitUiItem(
                id = "h4",
                name = "System Design Review",
                type = HabitType.TIMED,
                scheduleType = ScheduleType.DAILY,
                scheduleLabel = "Daily",
                colorArgb = HabitSwatches.Amber.colorArgb,
                iconKey = "brain",
                isMetToday = true,
                loggedMinutesToday = 50,
                dailyGoalMinutes = 45,
                todayNote = "Consistent hashing",
                streakCount = 15,
                streakUnitSuffix = "d",
                weeklyProgress = null,
            ),
        ),
        completedDueCount = 1,
        totalDueCount = 3,
        totalStudyMinutesToday = 75,
        hasAnyActiveHabits = true,
    )
}

@Preview(name = "TodayScreen Light", showBackground = true)
@Composable
private fun TodayScreenLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        TodayScreen(
            state = sampleTodayState(),
            onEvent = {},
            onCreateHabit = {},
            onHabitClick = {},
            onStartTimer = {},
            onOpenSettingsBackup = {},
        )
    }
}

@Preview(name = "TodayScreen Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun TodayScreenDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        TodayScreen(
            state = sampleTodayState(),
            onEvent = {},
            onCreateHabit = {},
            onHabitClick = {},
            onStartTimer = {},
            onOpenSettingsBackup = {},
        )
    }
}

@Preview(name = "TodayScreen Empty Light", showBackground = true)
@Composable
private fun TodayScreenEmptyPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        TodayScreen(
            state = sampleTodayState(empty = true),
            onEvent = {},
            onCreateHabit = {},
            onHabitClick = {},
            onStartTimer = {},
            onOpenSettingsBackup = {},
        )
    }
}
