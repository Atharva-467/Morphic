package com.morphic.habittracker.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.screens.editor.HabitEditorScreen
import com.morphic.habittracker.ui.screens.editor.HabitEditorUiEvent
import com.morphic.habittracker.ui.screens.editor.HabitEditorUiState
import com.morphic.habittracker.ui.theme.MorphicTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HabitEditorScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun saveWithBlankName_showsValidationError_thenAllowsValidSave() {
        var state by mutableStateOf(HabitEditorUiState(isLoading = false))
        var saveSubmitted = false

        composeRule.setContent {
            MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
                HabitEditorScreen(
                    state = state,
                    onEvent = { event ->
                        when (event) {
                            is HabitEditorUiEvent.NameChanged -> {
                                state = state.copy(
                                    name = event.value,
                                    nameError = if (event.value.isBlank()) "Enter a habit name" else null,
                                )
                            }
                            is HabitEditorUiEvent.TypeChanged -> {
                                state = state.copy(type = event.type)
                            }
                            is HabitEditorUiEvent.DailyGoalChanged -> {
                                state = state.copy(dailyGoalMinutesText = event.text, dailyGoalError = null)
                            }
                            HabitEditorUiEvent.SaveClicked -> {
                                if (state.name.isBlank()) {
                                    state = state.copy(nameError = "Enter a habit name")
                                } else {
                                    saveSubmitted = true
                                }
                            }
                            else -> Unit
                        }
                    },
                    onClose = {},
                )
            }
        }

        // Trigger validation error on blank name
        composeRule.onNodeWithText("Save").performClick()
        composeRule.onNodeWithText("Enter a habit name").assertIsDisplayed()

        // Fill valid habit name, switch to Timed Study, pick 45m preset, and save
        composeRule.onNodeWithText("Habit name").performTextReplacement("System Design")
        composeRule.onNodeWithText("Timed Study").performClick()
        composeRule.onNodeWithText("45m").performClick()
        composeRule.onNodeWithText("Save").performClick()

        assertTrue(saveSubmitted)
        assertEquals("System Design", state.name)
        assertEquals(HabitType.TIMED, state.type)
        assertEquals("45", state.dailyGoalMinutesText)
    }
}
