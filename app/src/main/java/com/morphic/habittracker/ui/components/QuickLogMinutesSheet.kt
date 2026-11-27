package com.morphic.habittracker.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals

private val QUICK_LOG_PRESETS = listOf(5, 15, 30, 45, 60)

/**
 * Material 3 modal bottom sheet for logging minutes and optional study notes on a TIMED habit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogMinutesSheet(
    habitTitle: String,
    currentMinutesToday: Int,
    dailyGoalMinutes: Int,
    accentColorArgb: Long,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (minutesToAdd: Int, note: String?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MorphicTokens.SheetShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        QuickLogMinutesSheetContent(
            habitTitle = habitTitle,
            currentMinutesToday = currentMinutesToday,
            dailyGoalMinutes = dailyGoalMinutes,
            accentColorArgb = accentColorArgb,
            initialNote = initialNote,
            onSave = onSave,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickLogMinutesSheetContent(
    habitTitle: String,
    currentMinutesToday: Int,
    dailyGoalMinutes: Int,
    accentColorArgb: Long,
    initialNote: String,
    onSave: (minutesToAdd: Int, note: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val swatch = HabitSwatches.fromArgb(accentColorArgb)
    var minutesInput by remember { mutableStateOf("15") }
    var noteInput by remember(initialNote) { mutableStateOf(initialNote) }

    val parsedMinutes = minutesInput.toIntOrNull()
    val validationError = when {
        minutesInput.isBlank() -> "Enter minutes to log"
        parsedMinutes == null || parsedMinutes <= 0 -> "Minutes must be greater than 0"
        parsedMinutes > 1440 -> "Minutes cannot exceed 1,440 per log"
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Log Study Time",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = habitTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = swatch.color,
                )
                Text(
                    text = "• $currentMinutesToday / $dailyGoalMinutes min today",
                    style = MaterialTheme.typography.bodySmall.withTabularNumerals(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QUICK_LOG_PRESETS.forEach { preset ->
                val selected = parsedMinutes == preset
                FilterChip(
                    selected = selected,
                    onClick = { minutesInput = preset.toString() },
                    label = {
                        Text(
                            text = "+${preset}m",
                            style = MaterialTheme.typography.labelLarge.withTabularNumerals(),
                        )
                    },
                    shape = MorphicTokens.ChipShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = swatch.color.copy(alpha = 0.16f),
                        selectedLabelColor = swatch.color,
                    ),
                )
            }
        }

        OutlinedTextField(
            value = minutesInput,
            onValueChange = { raw ->
                minutesInput = raw.filter { it.isDigit() }.take(4)
            },
            label = { Text("Minutes to add") },
            suffix = { Text("min") },
            singleLine = true,
            isError = validationError != null,
            supportingText = validationError?.let { error -> { Text(error) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MaterialTheme.typography.titleMedium.withTabularNumerals(),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = noteInput,
            onValueChange = { noteInput = it },
            label = { Text("Session note (optional)") },
            placeholder = { Text("e.g., Solved 3 graph problems") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                if (parsedMinutes != null && validationError == null) {
                    val trimmedNote = noteInput.trim().ifEmpty { null }
                    onSave(parsedMinutes, trimmedNote)
                }
            },
            enabled = validationError == null,
            shape = MorphicTokens.PillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = swatch.color,
                contentColor = swatch.onAccent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(
                text = if (parsedMinutes != null && validationError == null) {
                    "Save +${parsedMinutes} min"
                } else {
                    "Save Log"
                },
                style = MaterialTheme.typography.titleSmall.withTabularNumerals(),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Preview(name = "QuickLogSheet Light", showBackground = true)
@Composable
private fun QuickLogMinutesSheetLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            QuickLogMinutesSheetContent(
                habitTitle = "DSA Practice",
                currentMinutesToday = 25,
                dailyGoalMinutes = 45,
                accentColorArgb = HabitSwatches.Indigo.colorArgb,
                initialNote = "",
                onSave = { _, _ -> },
                modifier = Modifier.padding(top = 20.dp),
            )
        }
    }
}

@Preview(name = "QuickLogSheet Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun QuickLogMinutesSheetDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            QuickLogMinutesSheetContent(
                habitTitle = "Deep Work Reading",
                currentMinutesToday = 15,
                dailyGoalMinutes = 60,
                accentColorArgb = HabitSwatches.Teal.colorArgb,
                initialNote = "Chapter 4 notes",
                onSave = { _, _ -> },
                modifier = Modifier.padding(top = 20.dp),
            )
        }
    }
}
