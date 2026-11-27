package com.morphic.habittracker.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals

enum class BackupImportMode {
    MERGE,
    REPLACE_ALL,
}

@Immutable
data class BackupSummary(
    val habitCount: Int,
    val completionCount: Int,
    val reminderCount: Int,
    val exportedAtDisplay: String,
    val schemaVersion: Int,
)

/**
 * Confirmation modal displaying parsed backup counts and selectable Merge vs Replace All modes.
 */
@Composable
fun BackupPreviewDialog(
    summary: BackupSummary,
    onDismiss: () -> Unit,
    onConfirmImport: (BackupImportMode) -> Unit,
) {
    var selectedMode by remember { mutableStateOf(BackupImportMode.MERGE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MorphicTokens.HeroCardShape,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Restore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
        },
        title = {
            Text(
                text = "Restore Backup?",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "${summary.habitCount} habits · ${summary.completionCount} completions · ${summary.reminderCount} reminders",
                            style = MaterialTheme.typography.titleSmall.withTabularNumerals(),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Exported ${summary.exportedAtDisplay} (Schema v${summary.schemaVersion})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                ImportModeOptionCard(
                    title = "Merge with existing data",
                    subtitle = "Keeps current habits and adds missing records by ID. Higher values win on same-day logs.",
                    selected = selectedMode == BackupImportMode.MERGE,
                    isDestructive = false,
                    onClick = { selectedMode = BackupImportMode.MERGE },
                )

                ImportModeOptionCard(
                    title = "Replace all data",
                    subtitle = "Clears all current habits and completions before restoring. A safety snapshot is saved first.",
                    selected = selectedMode == BackupImportMode.REPLACE_ALL,
                    isDestructive = true,
                    onClick = { selectedMode = BackupImportMode.REPLACE_ALL },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmImport(selectedMode) },
                colors = if (selectedMode == BackupImportMode.REPLACE_ALL) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
            ) {
                Text(
                    text = if (selectedMode == BackupImportMode.REPLACE_ALL) {
                        "Replace & Restore"
                    } else {
                        "Merge & Restore"
                    },
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun ImportModeOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    isDestructive: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = when {
        selected && isDestructive -> MaterialTheme.colorScheme.error
        selected -> MaterialTheme.colorScheme.primary
        else -> MorphicTheme.extendedColors.subtleBorder
    }
    val containerColor = when {
        selected && isDestructive -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f)
        selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected && isDestructive) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(name = "BackupPreviewDialog Light", showBackground = true)
@Composable
private fun BackupPreviewDialogLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        Surface {
            BackupPreviewDialog(
                summary = BackupSummary(
                    habitCount = 12,
                    completionCount = 840,
                    reminderCount = 6,
                    exportedAtDisplay = "Nov 28, 2026",
                    schemaVersion = 1,
                ),
                onDismiss = {},
                onConfirmImport = {},
            )
        }
    }
}

@Preview(name = "BackupPreviewDialog Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun BackupPreviewDialogDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        Surface {
            BackupPreviewDialog(
                summary = BackupSummary(
                    habitCount = 8,
                    completionCount = 312,
                    reminderCount = 4,
                    exportedAtDisplay = "Nov 27, 2026",
                    schemaVersion = 1,
                ),
                onDismiss = {},
                onConfirmImport = {},
            )
        }
    }
}
