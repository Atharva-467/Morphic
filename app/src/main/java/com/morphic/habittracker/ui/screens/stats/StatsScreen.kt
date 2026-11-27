package com.morphic.habittracker.ui.screens.stats

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.ui.components.ContributionHeatmap
import com.morphic.habittracker.ui.components.HeatmapLegend
import com.morphic.habittracker.ui.components.MorphicEmptyState
import com.morphic.habittracker.ui.theme.HabitSwatches
import com.morphic.habittracker.ui.theme.MorphicTheme
import com.morphic.habittracker.ui.theme.MorphicTokens
import com.morphic.habittracker.ui.theme.withTabularNumerals
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.continuous
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.compose.common.insets
import com.patrykandpatrick.vico.compose.common.shader.verticalGradient
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.common.shader.ShaderProvider
import com.patrykandpatrick.vico.core.common.shape.CorneredShape
import com.patrykandpatrick.vico.core.common.shape.DashedShape
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun StatsRoute(
    onCreateHabit: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StatsScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        onCreateHabit = onCreateHabit,
    )
}

@Composable
fun StatsScreen(
    state: StatsUiState,
    onEvent: (StatsUiEvent) -> Unit,
    onCreateHabit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = state.selectedAccentColorArgb?.let {
        HabitSwatches.fromArgb(it).color
    } ?: MaterialTheme.colorScheme.primary

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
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

        if (!state.hasAnyHabits) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                MorphicEmptyState(
                    icon = Icons.Rounded.BarChart,
                    title = "No insights yet",
                    subtitle = "Create your first habit to unlock study charts, streaks, and heatmaps.",
                    ctaLabel = "Create Habit",
                    onCtaClick = onCreateHabit,
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = MorphicTokens.ScreenHorizontalPadding,
                end = MorphicTokens.ScreenHorizontalPadding,
                top = 12.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Insights",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = state.filterChips,
                            key = { it.habitId ?: "all" },
                        ) { chip ->
                            val selected = chip.habitId == state.selectedHabitId
                            val chipAccent = chip.colorArgb?.let { HabitSwatches.fromArgb(it).color }
                                ?: MaterialTheme.colorScheme.primary
                            FilterChip(
                                selected = selected,
                                onClick = { onEvent(StatsUiEvent.FilterSelected(chip.habitId)) },
                                label = { Text(chip.label) },
                                shape = MorphicTokens.ChipShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipAccent.copy(alpha = 0.16f),
                                    selectedLabelColor = chipAccent,
                                ),
                            )
                        }
                    }
                }
            }

            item(key = "kpi_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatsKpiCard(
                            label = "WEEKLY RATE",
                            value = "${state.weeklyCompletionPercent}%",
                            sublabel = "Last 7 days",
                            modifier = Modifier.weight(1f),
                        )
                        StatsKpiCard(
                            label = "MONTHLY RATE",
                            value = "${state.monthlyCompletionPercent}%",
                            sublabel = "Last 30 days",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatsKpiCard(
                            label = "STUDY TIME",
                            value = state.totalStudyWeekFormatted,
                            sublabel = "${state.totalStudyAllTimeFormatted} all time",
                            modifier = Modifier.weight(1f),
                        )
                        StatsKpiCard(
                            label = "BEST ACTIVE STREAK",
                            value = state.bestActiveStreak.toString(),
                            sublabel = "Across active habits",
                            highlightAmber = state.bestActiveStreak > 0,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "contribution_heatmap") {
                StatsCardContainer(
                    title = "CONSISTENCY HEATMAP",
                    subtitle = "Past 20 weeks",
                ) {
                    ContributionHeatmap(
                        endDate = state.today,
                        weeksCount = 20,
                        weekStartDay = state.weekStartDay,
                        levelsByDate = state.heatmapLevelsByDate,
                        accentColor = accentColor,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        HeatmapLegend(accentColor = accentColor)
                    }
                }
            }

            item(key = "study_bar_chart") {
                StatsCardContainer(
                    title = "MINUTES STUDIED",
                    subtitle = "Daily total",
                    trailingAction = {
                        SingleChoiceSegmentedButtonRow {
                            StudyRangeOption.entries.forEachIndexed { index, option ->
                                SegmentedButton(
                                    selected = state.studyRange == option,
                                    onClick = { onEvent(StatsUiEvent.StudyRangeSelected(option)) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = StudyRangeOption.entries.size,
                                    ),
                                ) {
                                    Text(option.label)
                                }
                            }
                        }
                    },
                ) {
                    StudyMinutesBarChart(
                        points = state.dailyStudyBars,
                        accentColor = accentColor,
                    )
                }
            }

            item(key = "consistency_line_chart") {
                StatsCardContainer(
                    title = "CONSISTENCY TREND",
                    subtitle = "Weekly completion rate (%)",
                ) {
                    ConsistencyTrendLineChart(
                        points = state.weeklyConsistencyTrend,
                        accentColor = accentColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsKpiCard(
    label: String,
    value: String,
    sublabel: String,
    modifier: Modifier = Modifier,
    highlightAmber: Boolean = false,
) {
    val extended = MorphicTheme.extendedColors
    Surface(
        modifier = modifier,
        shape = MorphicTokens.CardShape,
        color = if (highlightAmber) extended.streakAmberContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (highlightAmber) extended.streakAmber.copy(alpha = 0.4f) else extended.subtleBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (highlightAmber) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = extended.streakAmber,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlightAmber) {
                        extended.onStreakAmberContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.withTabularNumerals(),
                fontWeight = FontWeight.Bold,
                color = if (highlightAmber) {
                    extended.onStreakAmberContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.bodySmall,
                color = if (highlightAmber) {
                    extended.onStreakAmberContainer.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun StatsCardContainer(
    title: String,
    subtitle: String,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MorphicTokens.CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MorphicTheme.extendedColors.subtleBorder),
    ) {
        Column(
            modifier = Modifier.padding(MorphicTokens.CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }
            content()
        }
    }
}

@Composable
private fun StudyMinutesBarChart(
    points: List<ChartBarPoint>,
    accentColor: Color,
) {
    val modelProducer = remember { CartesianChartModelProducer() }
    val safePoints = remember(points) {
        points.ifEmpty { listOf(ChartBarPoint("Today", 0)) }
    }

    LaunchedEffect(safePoints) {
        modelProducer.runTransaction {
            columnSeries {
                series(safePoints.map { it.minutes })
            }
        }
    }

    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val markerSurface = MaterialTheme.colorScheme.surfaceContainerHighest
    val markerTextColor = MaterialTheme.colorScheme.onSurface

    val axisLabel = rememberTextComponent(
        color = labelColor,
        textSize = MaterialTheme.typography.labelSmall.fontSize,
    )
    val guideline = rememberLineComponent(
        fill = fill(gridColor.copy(alpha = 0.65f)),
        thickness = 1.dp,
        shape = DashedShape(dashLengthDp = 4f, gapLengthDp = 4f),
    )
    val barColumn = rememberLineComponent(
        fill = fill(accentColor),
        thickness = if (safePoints.size > 12) 8.dp else 18.dp,
        shape = CorneredShape.rounded(topLeftDp = 6f, topRightDp = 6f),
    )
    val marker = rememberDefaultCartesianMarker(
        label = rememberTextComponent(
            color = markerTextColor,
            textSize = MaterialTheme.typography.labelMedium.fontSize,
            background = rememberShapeComponent(
                fill = fill(markerSurface),
                shape = CorneredShape.rounded(allDp = 8f),
            ),
            padding = insets(horizontal = 8.dp, vertical = 4.dp),
        ),
    )

    val bottomFormatter = remember(safePoints) {
        CartesianValueFormatter { _, value, _ ->
            val idx = value.roundToInt().coerceIn(0, safePoints.lastIndex)
            safePoints[idx].label
        }
    }
    val startFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            "${value.roundToInt()}m"
        }
    }

    val chart = rememberCartesianChart(
        rememberColumnCartesianLayer(
            columnProvider = ColumnCartesianLayer.ColumnProvider.series(barColumn),
        ),
        startAxis = VerticalAxis.rememberStart(
            label = axisLabel,
            guideline = guideline,
            valueFormatter = startFormatter,
        ),
        bottomAxis = HorizontalAxis.rememberBottom(
            label = axisLabel,
            guideline = null,
            valueFormatter = bottomFormatter,
            itemPlacer = HorizontalAxis.ItemPlacer.aligned(
                spacing = { if (safePoints.size > 10) 5 else 1 },
            ),
        ),
        marker = marker,
    )

    CartesianChartHost(
        chart = chart,
        modelProducer = modelProducer,
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .semantics {
                contentDescription = "Minutes studied bar chart"
            },
    )
}

@Composable
private fun ConsistencyTrendLineChart(
    points: List<ChartTrendPoint>,
    accentColor: Color,
) {
    val modelProducer = remember { CartesianChartModelProducer() }
    val safePoints = remember(points) {
        points.ifEmpty { listOf(ChartTrendPoint("Now", 0)) }
    }

    LaunchedEffect(safePoints) {
        modelProducer.runTransaction {
            lineSeries {
                series(safePoints.map { it.completionPercent })
            }
        }
    }

    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val markerSurface = MaterialTheme.colorScheme.surfaceContainerHighest
    val markerTextColor = MaterialTheme.colorScheme.onSurface

    val axisLabel = rememberTextComponent(
        color = labelColor,
        textSize = MaterialTheme.typography.labelSmall.fontSize,
    )
    val guideline = rememberLineComponent(
        fill = fill(gridColor.copy(alpha = 0.65f)),
        thickness = 1.dp,
        shape = DashedShape(dashLengthDp = 4f, gapLengthDp = 4f),
    )

    val lineSpec = LineCartesianLayer.rememberLine(
        fill = LineCartesianLayer.LineFill.single(fill(accentColor)),
        stroke = LineCartesianLayer.LineStroke.continuous(thickness = 2.5.dp),
        areaFill = LineCartesianLayer.AreaFill.single(
            fill = fill(
                ShaderProvider.verticalGradient(
                    intArrayOf(
                        accentColor.copy(alpha = 0.30f).toArgb(),
                        accentColor.copy(alpha = 0.0f).toArgb(),
                    )
                )
            )
        ),
        pointConnector = LineCartesianLayer.PointConnector.cubic(),
    )

    val marker = rememberDefaultCartesianMarker(
        label = rememberTextComponent(
            color = markerTextColor,
            textSize = MaterialTheme.typography.labelMedium.fontSize,
            background = rememberShapeComponent(
                fill = fill(markerSurface),
                shape = CorneredShape.rounded(allDp = 8f),
            ),
            padding = insets(horizontal = 8.dp, vertical = 4.dp),
        ),
    )

    val bottomFormatter = remember(safePoints) {
        CartesianValueFormatter { _, value, _ ->
            val idx = value.roundToInt().coerceIn(0, safePoints.lastIndex)
            safePoints[idx].label
        }
    }
    val startFormatter = remember {
        CartesianValueFormatter { _, value, _ ->
            "${value.roundToInt()}%"
        }
    }

    val chart = rememberCartesianChart(
        rememberLineCartesianLayer(
            lineProvider = LineCartesianLayer.LineProvider.series(lineSpec),
            rangeProvider = CartesianLayerRangeProvider.fixed(minY = 0.0, maxY = 100.0),
        ),
        startAxis = VerticalAxis.rememberStart(
            label = axisLabel,
            guideline = guideline,
            valueFormatter = startFormatter,
        ),
        bottomAxis = HorizontalAxis.rememberBottom(
            label = axisLabel,
            guideline = null,
            valueFormatter = bottomFormatter,
        ),
        marker = marker,
    )

    CartesianChartHost(
        chart = chart,
        modelProducer = modelProducer,
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .semantics {
                contentDescription = "Weekly consistency trend line chart"
            },
    )
}

private fun sampleStatsState(): StatsUiState {
    val today = LocalDate.of(2026, 11, 28)
    val levels = buildMap {
        for (i in 0..130) {
            put(today.minusDays(i.toLong()), (i * 2) % 5)
        }
    }
    return StatsUiState(
        isLoading = false,
        hasAnyHabits = true,
        filterChips = listOf(
            StatsFilterChipItem(null, "All Habits", null),
            StatsFilterChipItem("h1", "DSA Practice", HabitSwatches.Indigo.colorArgb),
            StatsFilterChipItem("h2", "Read 20 pages", HabitSwatches.Teal.colorArgb),
        ),
        selectedHabitId = null,
        weeklyCompletionPercent = 82,
        monthlyCompletionPercent = 76,
        totalStudyWeekFormatted = "4h 45m",
        totalStudyAllTimeFormatted = "38h 20m",
        bestActiveStreak = 14,
        today = today,
        weekStartDay = DayOfWeek.MONDAY,
        heatmapLevelsByDate = levels,
        dailyStudyBars = listOf(
            ChartBarPoint("Mon", 45),
            ChartBarPoint("Tue", 30),
            ChartBarPoint("Wed", 60),
            ChartBarPoint("Thu", 40),
            ChartBarPoint("Fri", 75),
            ChartBarPoint("Sat", 50),
            ChartBarPoint("Sun", 35),
        ),
        weeklyConsistencyTrend = listOf(
            ChartTrendPoint("10/12", 55),
            ChartTrendPoint("10/19", 68),
            ChartTrendPoint("10/26", 72),
            ChartTrendPoint("11/2", 64),
            ChartTrendPoint("11/9", 80),
            ChartTrendPoint("11/16", 78),
            ChartTrendPoint("11/23", 86),
        ),
    )
}

@Preview(name = "StatsScreen Light", showBackground = true)
@Composable
private fun StatsScreenLightPreview() {
    MorphicTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
        StatsScreen(
            state = sampleStatsState(),
            onEvent = {},
            onCreateHabit = {},
        )
    }
}

@Preview(name = "StatsScreen Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun StatsScreenDarkPreview() {
    MorphicTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
        StatsScreen(
            state = sampleStatsState(),
            onEvent = {},
            onCreateHabit = {},
        )
    }
}
