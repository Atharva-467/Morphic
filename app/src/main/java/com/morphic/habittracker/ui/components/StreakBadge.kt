package com.morphic.habittracker.ui.components

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals

/**
 * Compact streak pill displaying a flame icon + tabular streak count (e.g., "12d" or "4w").
 */
@Composable
fun StreakBadge(
    streakCount: Int,
    modifier: Modifier = Modifier,
    unitSuffix: String = "d",
) {
    val isActive = streakCount > 0
    val extendedColors = MorphicTheme.extendedColors

    val containerColor by animateColorAsState(
        targetValue = if (isActive) {
            extendedColors.streakAmberContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "StreakBadgeContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isActive) {
            extendedColors.onStreakAmberContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "StreakBadgeContent",
    )
    val flameColor by animateColorAsState(
        targetValue = if (isActive) {
            extendedColors.streakAmber
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        },
        label = "StreakBadgeFlame",
    )

    val unitDescription = if (unitSuffix == "w") "weeks" else "days"

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Current streak: $streakCount $unitDescription"
        },
        shape = MorphicTokens.PillShape,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = flameColor,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "$streakCount$unitSuffix",
                style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
        }
    }
}

@Preview(name = "StreakBadge Light", showBackground = true)
@Composable
private fun StreakBadgeLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StreakBadge(streakCount = 14, unitSuffix = "d")
                StreakBadge(streakCount = 4, unitSuffix = "w")
                StreakBadge(streakCount = 0, unitSuffix = "d")
            }
        }
    }
}

@Preview(name = "StreakBadge Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun StreakBadgeDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StreakBadge(streakCount = 21, unitSuffix = "d")
                StreakBadge(streakCount = 6, unitSuffix = "w")
                StreakBadge(streakCount = 0, unitSuffix = "d")
            }
        }
    }
}
