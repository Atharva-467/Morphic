package com.morphic.habittracker.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens

/**
 * Calm, centered empty state with tinted icon badge, concise copy, and optional primary CTA.
 */
@Composable
fun MorphicEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(34.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        if (ctaLabel != null && onCtaClick != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onCtaClick,
                shape = MorphicTokens.PillShape,
            ) {
                Text(text = ctaLabel)
            }
        }
    }
}

@Preview(name = "EmptyState Light", showBackground = true)
@Composable
private fun MorphicEmptyStateLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        Surface {
            MorphicEmptyState(
                icon = Icons.Rounded.AutoAwesome,
                title = "Build your first rhythm",
                subtitle = "Start with one small daily check-in or focused study block.",
                ctaLabel = "Create First Habit",
                onCtaClick = {},
            )
        }
    }
}

@Preview(name = "EmptyState Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MorphicEmptyStateDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        Surface {
            MorphicEmptyState(
                icon = Icons.Rounded.AutoAwesome,
                title = "Nothing scheduled today",
                subtitle = "Enjoy your rest day or tap below to add a new habit.",
                ctaLabel = "New Habit",
                onCtaClick = {},
            )
        }
    }
}
