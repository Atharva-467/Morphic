package com.morphic.habittracker.ui.screens.timer

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.timer.TimerMode
import com.morphic.habittracker.ui.components.MorphicProgressRing
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals

@Composable
fun StudyTimerRoute(
    onBack: () -> Unit,
    viewModel: StudyTimerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler {
        viewModel.onEvent(StudyTimerUiEvent.BackClicked)
    }

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                StudyTimerViewModel.TimerNavEvent.NavigateBack,
                is StudyTimerViewModel.TimerNavEvent.Finished -> onBack()
            }
        }
    }

    StudyTimerScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        onKeepRunningBack = viewModel::keepRunningAndNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyTimerScreen(
    state: StudyTimerUiState,
    onEvent: (StudyTimerUiEvent) -> Unit,
    onKeepRunningBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val swatch = HabitSwatches.fromArgb(state.colorArgb)
    val isDark = MorphicTheme.extendedColors.isDark
    val subtleTint = (if (isDark) swatch.darkContainer else swatch.lightContainer)
        .copy(alpha = 0.25f)
        .compositeOver(MaterialTheme.colorScheme.background)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = subtleTint,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = { onEvent(StudyTimerUiEvent.BackClicked) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = state.habitName.ifBlank { "Study Timer" },
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Surface(
                            shape = MorphicTokens.PillShape,
                            color = if (isDark) swatch.darkContainer else swatch.lightContainer,
                        ) {
                            Text(
                                text = "Goal: ${state.dailyGoalMinutes}m · ${state.loggedMinutesToday}m logged today",
                                style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                                color = swatch.color,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            )
                        }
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth(0.75f),
            ) {
                SegmentedButton(
                    selected = state.mode == TimerMode.COUNTDOWN,
                    onClick = { onEvent(StudyTimerUiEvent.ModeSelected(TimerMode.COUNTDOWN)) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) {
                    Text("Countdown")
                }
                SegmentedButton(
                    selected = state.mode == TimerMode.STOPWATCH,
                    onClick = { onEvent(StudyTimerUiEvent.ModeSelected(TimerMode.STOPWATCH)) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) {
                    Text("Stopwatch")
                }
            }

            MorphicProgressRing(
                progress = state.progressFraction,
                centerLabel = state.formattedTime,
                subtitleLabel = when {
                    state.isRunning -> "FOCUSING"
                    state.hasStarted -> "PAUSED"
                    else -> "READY"
                },
                size = 252.dp,
                strokeWidth = 14.dp,
                accentColor = swatch.color,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                centerTextStyle = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 46.sp,
                    lineHeight = 52.sp,
                ).withTabularNumerals(),
                accessibilityLabel = "Study timer ${state.formattedTime}",
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = { onEvent(StudyTimerUiEvent.TogglePlayPause) },
                    shape = MorphicTokens.PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = swatch.color,
                        contentColor = swatch.onAccent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                ) {
                    Icon(
                        imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.isRunning) {
                            "Pause"
                        } else if (state.hasStarted) {
                            "Resume"
                        } else {
                            "Start Focus"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { onEvent(StudyTimerUiEvent.Reset) },
                        enabled = state.hasStarted,
                        shape = MorphicTokens.PillShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset")
                    }

                    FilledTonalButton(
                        onClick = { onEvent(StudyTimerUiEvent.FinishAndLog) },
                        enabled = state.elapsedSeconds > 0L,
                        shape = MorphicTokens.PillShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Finish & Log")
                    }
                }
            }
        }
    }

    if (state.showLeaveRunningDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(StudyTimerUiEvent.DismissLeaveDialog) },
            title = { Text("Keep timer running?") },
            text = {
                Text("Your focus timer can continue running in the background notification while you browse other screens.")
            },
            confirmButton = {
                Button(onClick = onKeepRunningBack) {
                    Text("Keep Running")
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(StudyTimerUiEvent.StopAndDiscard) }) {
                    Text("Stop & Discard")
                }
            },
        )
    }
}

@Preview(name = "StudyTimer Light", showBackground = true)
@Composable
private fun StudyTimerLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        StudyTimerScreen(
            state = StudyTimerUiState(
                isLoading = false,
                habitId = "h1",
                habitName = "DSA Practice",
                colorArgb = HabitSwatches.Indigo.colorArgb,
                dailyGoalMinutes = 45,
                loggedMinutesToday = 15,
                mode = TimerMode.COUNTDOWN,
                elapsedSeconds = 605L,
                targetSeconds = 1800L,
                formattedTime = "19:55",
                progressFraction = 605f / 1800f,
                isRunning = true,
                hasStarted = true,
            ),
            onEvent = {},
            onKeepRunningBack = {},
        )
    }
}

@Preview(name = "StudyTimer Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun StudyTimerDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        StudyTimerScreen(
            state = StudyTimerUiState(
                isLoading = false,
                habitId = "h2",
                habitName = "System Design Reading",
                colorArgb = HabitSwatches.Teal.colorArgb,
                dailyGoalMinutes = 60,
                loggedMinutesToday = 0,
                mode = TimerMode.STOPWATCH,
                elapsedSeconds = 1520L,
                targetSeconds = 3600L,
                formattedTime = "25:20",
                progressFraction = 1520f / 3600f,
                isRunning = false,
                hasStarted = true,
            ),
            onEvent = {},
            onKeepRunningBack = {},
        )
    }
}
