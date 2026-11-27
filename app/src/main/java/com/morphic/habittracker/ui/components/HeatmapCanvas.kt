package com.morphic.habittracker.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * Intensity level from 0 (0%) through 4 (100%) for heatmap cells.
 */
@Immutable
data class HeatmapDayCell(
    val date: LocalDate,
    val level: Int,
    val isFuture: Boolean = false,
)

private val HEATMAP_ALPHAS = floatArrayOf(0f, 0.25f, 0.50f, 0.75f, 1.0f)

@Composable
private fun heatmapLevelColor(
    level: Int,
    accentColor: Color,
    emptyColor: Color,
): Color {
    val clamped = level.coerceIn(0, 4)
    return if (clamped == 0) emptyColor else accentColor.copy(alpha = HEATMAP_ALPHAS[clamped])
}

/**
 * 5-step visual legend: Less [0%][25%][50%][75%][100%] More.
 */
@Composable
fun HeatmapLegend(
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val cornerPx = with(LocalDensity.current) { MorphicTokens.HeatmapCellRadius.toPx() }
    val levelColors = remember(accentColor, emptyColor) {
        List(5) { idx ->
            if (idx == 0) emptyColor else accentColor.copy(alpha = HEATMAP_ALPHAS[idx])
        }
    }

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Activity intensity legend from less to more"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "Less",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Canvas(modifier = Modifier.size(width = 76.dp, height = 12.dp)) {
            val cellSize = 12.dp.toPx()
            val gap = 4.dp.toPx()
            val radius = CornerRadius(cornerPx, cornerPx)
            val rectSize = Size(cellSize, cellSize)
            for (index in 0 until 5) {
                drawRoundRect(
                    color = levelColors[index],
                    topLeft = Offset(index * (cellSize + gap), 0f),
                    size = rectSize,
                    cornerRadius = radius,
                )
            }
        }
        Text(
            text = "More",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Tappable single-month calendar heatmap aligned to [weekStartDay].
 */
@Composable
fun MonthlyCalendarHeatmap(
    yearMonth: YearMonth,
    today: LocalDate,
    weekStartDay: DayOfWeek,
    levelsByDate: Map<LocalDate, Int>,
    selectedDate: LocalDate?,
    accentColor: Color,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val orderedWeekdays = remember(weekStartDay) {
        List(7) { offset ->
            DayOfWeek.of(((weekStartDay.value - 1 + offset) % 7) + 1)
        }
    }

    val calendarSlots = remember(yearMonth, weekStartDay) {
        val firstOfMonth = yearMonth.atDay(1)
        val leadingEmpty = (firstOfMonth.dayOfWeek.value - weekStartDay.value + 7) % 7
        val daysInMonth = yearMonth.lengthOfMonth()
        val totalSlots = ((leadingEmpty + daysInMonth + 6) / 7) * 7
        List(totalSlots) { index ->
            val dayNumber = index - leadingEmpty + 1
            if (dayNumber in 1..daysInMonth) yearMonth.atDay(dayNumber) else null
        }
    }

    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val cellShape = remember { RoundedCornerShape(MorphicTokens.HeatmapCellRadius) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            orderedWeekdays.forEach { dayOfWeek ->
                Text(
                    text = dayOfWeek.getDisplayName(TextStyle.NARROW, androidx.compose.ui.text.intl.Locale.current.platformLocale),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val rows = remember(calendarSlots) { calendarSlots.chunked(7) }
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                week.forEach { date ->
                    if (date == null) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    } else {
                        val isFuture = date.isAfter(today)
                        val level = if (isFuture) 0 else (levelsByDate[date] ?: 0).coerceIn(0, 4)
                        val isSelected = date == selectedDate
                        val isToday = date == today
                        val fillColor = if (isFuture) {
                            emptyColor.copy(alpha = 0.45f)
                        } else {
                            heatmapLevelColor(level, accentColor, emptyColor)
                        }
                        val textColor = when {
                            isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            level >= 3 -> Color.White
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val borderModifier = when {
                            isSelected -> Modifier.border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.onSurface,
                                shape = cellShape,
                            )
                            isToday -> Modifier.border(
                                width = 1.5.dp,
                                color = accentColor,
                                shape = cellShape,
                            )
                            else -> Modifier
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(cellShape)
                                .background(fillColor)
                                .then(borderModifier)
                                .clickable(
                                    enabled = !isFuture,
                                    role = Role.Button,
                                    onClick = { onDayClick(date) },
                                )
                                .semantics {
                                    contentDescription = buildString {
                                        append(date.format(dateFormatter))
                                        if (isToday) append(", Today")
                                        append(", intensity level $level of 4")
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelMedium.withTabularNumerals(),
                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = textColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Horizontally scrollable GitHub-style contribution heatmap rendered on a single Compose Canvas.
 */
@Composable
fun ContributionHeatmap(
    endDate: LocalDate,
    weeksCount: Int,
    weekStartDay: DayOfWeek,
    levelsByDate: Map<LocalDate, Int>,
    accentColor: Color,
    modifier: Modifier = Modifier,
    cellSize: Dp = 14.dp,
    cellGap: Dp = 4.dp,
) {
    val safeWeeks = weeksCount.coerceIn(12, 52)
    val orderedWeekdays = remember(weekStartDay) {
        List(7) { offset ->
            DayOfWeek.of(((weekStartDay.value - 1 + offset) % 7) + 1)
        }
    }

    val startOfLastWeek = remember(endDate, weekStartDay) {
        val delta = (endDate.dayOfWeek.value - weekStartDay.value + 7) % 7
        endDate.minusDays(delta.toLong())
    }
    val gridStartDate = remember(startOfLastWeek, safeWeeks) {
        startOfLastWeek.minusWeeks((safeWeeks - 1).toLong())
    }

    val monthHeaders = remember(gridStartDate, safeWeeks) {
        var lastMonth = -1
        List(safeWeeks) { weekIdx ->
            val weekDate = gridStartDate.plusWeeks(weekIdx.toLong())
            if (weekDate.monthValue != lastMonth) {
                lastMonth = weekDate.monthValue
                weekDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            } else {
                ""
            }
        }
    }

    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val futureColor = emptyColor.copy(alpha = 0.35f)
    val levelPalette = remember(accentColor, emptyColor) {
        List(5) { idx ->
            if (idx == 0) emptyColor else accentColor.copy(alpha = HEATMAP_ALPHAS[idx])
        }
    }

    val cellColorsGrid = remember(gridStartDate, safeWeeks, endDate, levelsByDate, levelPalette, futureColor) {
        Array(safeWeeks) { weekIdx ->
            Array(7) { dayIdx ->
                val date = gridStartDate.plusWeeks(weekIdx.toLong()).plusDays(dayIdx.toLong())
                if (date.isAfter(endDate)) {
                    futureColor
                } else {
                    val level = (levelsByDate[date] ?: 0).coerceIn(0, 4)
                    levelPalette[level]
                }
            }
        }
    }

    val density = LocalDensity.current
    val cellPx = with(density) { cellSize.toPx() }
    val gapPx = with(density) { cellGap.toPx() }
    val cornerPx = with(density) { MorphicTokens.HeatmapCellRadius.toPx() }
    val cellSquareSize = remember(cellPx) { Size(cellPx, cellPx) }
    val cellCornerRadius = remember(cornerPx) { CornerRadius(cornerPx, cornerPx) }

    val gridWidth = cellSize * safeWeeks + cellGap * (safeWeeks - 1)
    val gridHeight = cellSize * 7 + cellGap * 6
    val scrollState = rememberScrollState(initial = Int.MAX_VALUE)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Contribution heatmap for the past $safeWeeks weeks"
            },
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(
            modifier = Modifier.padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(cellGap),
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            orderedWeekdays.forEachIndexed { idx, day ->
                Box(
                    modifier = Modifier.height(cellSize),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    if (idx % 2 == 0) {
                        Text(
                            text = day.getDisplayName(TextStyle.SHORT, androidx.compose.ui.text.intl.Locale.current.platformLocale).take(2),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.horizontalScroll(scrollState),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(cellGap),
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                monthHeaders.forEach { label ->
                    Box(modifier = Modifier.width(cellSize)) {
                        if (label.isNotEmpty()) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .width(gridWidth)
                    .height(gridHeight),
            ) {
                val step = cellPx + gapPx
                for (weekIdx in 0 until safeWeeks) {
                    val x = weekIdx * step
                    val column = cellColorsGrid[weekIdx]
                    for (dayIdx in 0 until 7) {
                        drawRoundRect(
                            color = column[dayIdx],
                            topLeft = Offset(x, dayIdx * step),
                            size = cellSquareSize,
                            cornerRadius = cellCornerRadius,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Heatmaps Light", showBackground = true)
@Composable
private fun HeatmapsLightPreview() {
    val today = LocalDate.of(2026, 11, 28)
    val sampleLevels = remember {
        buildMap {
            for (i in 0..140) {
                val date = today.minusDays(i.toLong())
                val lvl = when {
                    i % 7 == 0 -> 0
                    i % 5 == 0 -> 4
                    i % 3 == 0 -> 3
                    i % 2 == 0 -> 2
                    else -> 1
                }
                put(date, lvl)
            }
        }
    }

    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MonthlyCalendarHeatmap(
                    yearMonth = YearMonth.of(2026, 11),
                    today = today,
                    weekStartDay = DayOfWeek.MONDAY,
                    levelsByDate = sampleLevels,
                    selectedDate = today.minusDays(2),
                    accentColor = HabitSwatches.Indigo.color,
                    onDayClick = {},
                )
                HeatmapLegend(accentColor = HabitSwatches.Indigo.color)
                ContributionHeatmap(
                    endDate = today,
                    weeksCount = 20,
                    weekStartDay = DayOfWeek.MONDAY,
                    levelsByDate = sampleLevels,
                    accentColor = HabitSwatches.Teal.color,
                )
            }
        }
    }
}

@Preview(name = "Heatmaps Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun HeatmapsDarkPreview() {
    val today = LocalDate.of(2026, 11, 28)
    val sampleLevels = remember {
        buildMap {
            for (i in 0..120) {
                put(today.minusDays(i.toLong()), (i * 3) % 5)
            }
        }
    }

    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MonthlyCalendarHeatmap(
                    yearMonth = YearMonth.of(2026, 11),
                    today = today,
                    weekStartDay = DayOfWeek.SUNDAY,
                    levelsByDate = sampleLevels,
                    selectedDate = today,
                    accentColor = HabitSwatches.Amber.color,
                    onDayClick = {},
                )
                ContributionHeatmap(
                    endDate = today,
                    weeksCount = 16,
                    weekStartDay = DayOfWeek.MONDAY,
                    levelsByDate = sampleLevels,
                    accentColor = HabitSwatches.Violet.color,
                )
            }
        }
    }
}
