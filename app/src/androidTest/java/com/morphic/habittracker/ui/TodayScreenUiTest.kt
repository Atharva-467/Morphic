package com.morphic.habittracker.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.components.QuickLogMinutesSheetContent
import com.morphic.habittracker.ui.screens.today.TodayHabitUiItem
import com.morphic.habittracker.ui.screens.today.TodayScreen
import com.morphic.habittracker.ui.screens.today.TodayUiEvent
import com.morphic.habittracker.ui.screens.today.TodayUiState
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class TodayScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyState_displaysCtaAndInvokesCreateCallback() {
        var createClicked = false
        composeRule.setContent {
            MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
                TodayScreen(
                    state = TodayUiState(
                        isLoading = false,
                        logicalToday = LocalDate.of(2026, 11, 28),
                        formattedDate = "Sat, Nov 28",
                        hasAnyActiveHabits = false,
                    ),
                    onEvent = {},
                    onCreateHabit = { createClicked = true },
                    onHabitClick = {},
                    onStartTimer = {},
                    onOpenSettingsBackup = {},
                )
            }
        }

        composeRule.onNodeWithText("Build your first rhythm").assertIsDisplayed()
        composeRule.onNodeWithText("Create First Habit").performClick()
        assertTrue(createClicked)
    }

    @Test
    fun checkAndTimedHabits_triggerToggleAndQuickLogEvents() {
        val emittedEvents = mutableListOf<TodayUiEvent>()
        val state = TodayUiState(
            isLoading = false,
            logicalToday = LocalDate.of(2026, 11, 28),
            formattedDate = "Sat, Nov 28",
            hasAnyActiveHabits = true,
            completedDueCount = 0,
            totalDueCount = 2,
            dueTodayItems = listOf(
                TodayHabitUiItem(
                    id = "check-1",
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
                    streakCount = 5,
                    streakUnitSuffix = "d",
                    weeklyProgress = null,
                ),
                TodayHabitUiItem(
                    id = "timed-1",
                    name = "DSA Practice",
                    type = HabitType.TIMED,
                    scheduleType = ScheduleType.DAILY,
                    scheduleLabel = "Daily",
                    colorArgb = HabitSwatches.Indigo.colorArgb,
                    iconKey = "code",
                    isMetToday = false,
                    loggedMinutesToday = 15,
                    dailyGoalMinutes = 45,
                    todayNote = "",
                    streakCount = 3,
                    streakUnitSuffix = "d",
                    weeklyProgress = null,
                ),
            ),
        )

        composeRule.setContent {
            MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
                TodayScreen(
                    state = state,
                    onEvent = { emittedEvents.add(it) },
                    onCreateHabit = {},
                    onHabitClick = {},
                    onStartTimer = {},
                    onOpenSettingsBackup = {},
                )
            }
        }

        composeRule.onNodeWithText("0 of 2 completed").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Complete Read 20 pages").performClick()
        assertEquals(TodayUiEvent.ToggleHabit("check-1"), emittedEvents.first())

        composeRule.onNodeWithContentDescription("Quick log minutes for DSA Practice").performClick()
        assertEquals(TodayUiEvent.OpenQuickLog("timed-1"), emittedEvents[1])
    }

    @Test
    fun quickLogMinutesSheetContent_logsSelectedPresetAndNote() {
        var savedMinutes: Int? = null
        var savedNote: String? = null

        composeRule.setContent {
            MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
                QuickLogMinutesSheetContent(
                    habitTitle = "DSA Practice",
                    currentMinutesToday = 15,
                    dailyGoalMinutes = 45,
                    accentColorArgb = HabitSwatches.Indigo.colorArgb,
                    initialNote = "",
                    onSave = { minutes, note ->
                        savedMinutes = minutes
                        savedNote = note
                    },
                )
            }
        }

        composeRule.onNodeWithText("+30m").performClick()
        composeRule.onNodeWithText("Session note (optional)").performTextReplacement("Binary search")
        composeRule.onNodeWithText("Save +30 min").performClick()

        assertEquals(30, savedMinutes)
        assertEquals("Binary search", savedNote)
    }
}
