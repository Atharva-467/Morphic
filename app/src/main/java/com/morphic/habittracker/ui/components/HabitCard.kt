package com.morphic.habittracker.ui.components

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.theme.HabitIcons
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals

/**
 * Compact dot strip indicating weekly-target habit progress (e.g. 2 / 4 days this week).
 */
@Composable
fun WeeklyProgressDots(
    completedCount: Int,
    targetCount: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val safeTarget = targetCount.coerceIn(1, 7)
    val clampedDone = completedCount.coerceIn(0, safeTarget)
    Row(
        modifier = modifier.semantics {
            contentDescription = "$clampedDone of $safeTarget weekly days completed"
        },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(safeTarget) { index ->
            val filled = index < clampedDone
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(
                        if (filled) accentColor else MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$clampedDone/$safeTarget wk",
            style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Cohesive card for CHECK-type habits with a 44.dp tinted icon container, schedule/streak subtitle,
 * and a 48.dp animated circular completion button with haptic feedback.
 */
@Composable
fun CheckHabitCard(
    title: String,
    subtitle: String,
    iconKey: String,
    colorArgb: Long,
    isCompleted: Boolean,
    streakCount: Int,
    streakUnit: String,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    weeklyProgress: Pair<Int, Int>? = null,
) {
    val haptic = LocalHapticFeedback.current
    val swatch = HabitSwatches.fromArgb(colorArgb)
    val isDark = MorphicTheme.extendedColors.isDark
    val iconContainerColor = if (isDark) swatch.darkContainer else swatch.lightContainer
    val contentAlpha by animateFloatAsState(
        targetValue = if (isCompleted) 0.72f else 1f,
        label = "CheckCardAlpha",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                stateDescription = if (isCompleted) "Completed" else "Not completed"
            },
        shape = MorphicTokens.CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MorphicTokens.CardInnerPadding, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HabitIcons.vectorFor(iconKey),
                    contentDescription = null,
                    tint = swatch.color,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(contentAlpha),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    StreakBadge(
                        streakCount = streakCount,
                        unitSuffix = streakUnit,
                    )
                }
                if (weeklyProgress != null) {
                    WeeklyProgressDots(
                        completedCount = weeklyProgress.first,
                        targetCount = weeklyProgress.second,
                        accentColor = swatch.color,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            AnimatedCheckCircleButton(
                checked = isCompleted,
                accentColor = swatch.color,
                onAccentColor = swatch.onAccent,
                habitTitle = title,
                onClick = {
                    haptic.performHapticFeedback(
                        if (isCompleted) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress
                    )
                    onToggle()
                },
            )
        }
    }
}

@Composable
private fun AnimatedCheckCircleButton(
    checked: Boolean,
    accentColor: Color,
    onAccentColor: Color,
    habitTitle: String,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.0f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "CheckCircleScale",
    )
    val fillColor by animateColorAsState(
        targetValue = if (checked) accentColor else Color.Transparent,
        label = "CheckCircleFill",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        label = "CheckCircleBorder",
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Checkbox,
                onClickLabel = if (checked) "Mark $habitTitle incomplete" else "Mark $habitTitle done",
                onClick = onClick,
            )
            .semantics {
                contentDescription = if (checked) "$habitTitle completed" else "Complete $habitTitle"
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(fillColor)
                .border(width = 2.dp, color = borderColor, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = onAccentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Cohesive card for TIMED-type habits with progress readout, rounded accent progress bar,
 * and dual quick-log (+) and Play timer controls.
 */
@Composable
fun TimedHabitCard(
    title: String,
    loggedMinutes: Int,
    goalMinutes: Int,
    iconKey: String,
    colorArgb: Long,
    streakCount: Int,
    streakUnit: String,
    onQuickLogClick: () -> Unit,
    onStartTimerClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    weeklyProgress: Pair<Int, Int>? = null,
) {
    val swatch = HabitSwatches.fromArgb(colorArgb)
    val isDark = MorphicTheme.extendedColors.isDark
    val iconContainerColor = if (isDark) swatch.darkContainer else swatch.lightContainer
    val safeGoal = goalMinutes.coerceAtLeast(1)
    val progress = (loggedMinutes.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val isGoalMet = loggedMinutes >= safeGoal
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "TimedCardProgress",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                stateDescription = "$loggedMinutes of $safeGoal minutes logged"
            },
        shape = MorphicTokens.CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = MorphicTokens.CardInnerPadding, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HabitIcons.vectorFor(iconKey),
                    contentDescription = null,
                    tint = swatch.color,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    StreakBadge(
                        streakCount = streakCount,
                        unitSuffix = streakUnit,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "$loggedMinutes / $safeGoal min",
                        style = MaterialTheme.typography.bodySmall.withTabularNumerals(),
                        fontWeight = if (isGoalMet) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isGoalMet) swatch.color else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (weeklyProgress != null) {
                        WeeklyProgressDots(
                            completedCount = weeklyProgress.first,
                            targetCount = weeklyProgress.second,
                            accentColor = swatch.color,
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(MorphicTokens.PillShape),
                    color = swatch.color,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round,
                    drawStopIndicator = {},
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onQuickLogClick,
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Quick log minutes for $title",
                )
            }

            IconButton(
                onClick = onStartTimerClick,
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = iconContainerColor,
                    contentColor = swatch.color,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Start study timer for $title",
                )
            }
        }
    }
}

@Preview(name = "HabitCards Light", showBackground = true)
@Composable
private fun HabitCardsLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CheckHabitCard(
                    title = "Read 20 pages",
                    subtitle = "Daily",
                    iconKey = "book",
                    colorArgb = HabitSwatches.Teal.colorArgb,
                    isCompleted = false,
                    streakCount = 12,
                    streakUnit = "d",
                    onToggle = {},
                    onClick = {},
                )
                CheckHabitCard(
                    title = "Morning Run",
                    subtitle = "3x per week",
                    iconKey = "run",
                    colorArgb = HabitSwatches.Coral.colorArgb,
                    isCompleted = true,
                    streakCount = 4,
                    streakUnit = "w",
                    onToggle = {},
                    onClick = {},
                    weeklyProgress = 2 to 3,
                )
                TimedHabitCard(
                    title = "DSA Practice",
                    loggedMinutes = 25,
                    goalMinutes = 45,
                    iconKey = "code",
                    colorArgb = HabitSwatches.Indigo.colorArgb,
                    streakCount = 9,
                    streakUnit = "d",
                    onQuickLogClick = {},
                    onStartTimerClick = {},
                    onClick = {},
                )
            }
        }
    }
}

@Preview(name = "HabitCards Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun HabitCardsDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CheckHabitCard(
                    title = "Evening Meditation",
                    subtitle = "Mon, Wed, Fri",
                    iconKey = "meditation",
                    colorArgb = HabitSwatches.Violet.colorArgb,
                    isCompleted = true,
                    streakCount = 7,
                    streakUnit = "d",
                    onToggle = {},
                    onClick = {},
                )
                TimedHabitCard(
                    title = "System Design Study",
                    loggedMinutes = 60,
                    goalMinutes = 60,
                    iconKey = "brain",
                    colorArgb = HabitSwatches.Amber.colorArgb,
                    streakCount = 15,
                    streakUnit = "d",
                    onQuickLogClick = {},
                    onStartTimerClick = {},
                    onClick = {},
                )
            }
        }
    }
}
