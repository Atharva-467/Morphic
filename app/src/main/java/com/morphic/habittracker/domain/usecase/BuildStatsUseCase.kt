package com.morphic.habittracker.domain.usecase

import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.DailyStudyPoint
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitDetailStats
import com.morphic.habittracker.domain.model.HabitStats
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.StreakPolicy
import com.morphic.habittracker.domain.model.WeeklyTrendPoint
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Pure Kotlin statistics & heatmap builder with zero Android dependencies.
 */
class BuildStatsUseCase @Inject constructor(
    private val computeStreakUseCase: ComputeStreakUseCase,
) {

    fun buildHabitDetailStats(
        habit: Habit,
        completions: List<Completion>,
        today: LocalDate,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
        policy: StreakPolicy = StreakPolicy(),
    ): HabitDetailStats {
        val todayEpoch = today.toEpochDay()
        val habitCompletions = completions.filter { it.habitId == habit.id && it.epochDay <= todayEpoch }
        val streakInfo = computeStreakUseCase(habit, habitCompletions, today, weekStartDay, policy)

        val metDays = habitCompletions
            .filter { habit.isMetByValue(it.value) }
            .map { it.epochDay }
            .toSet()

        val totalStudyMinutes = if (habit.type == HabitType.TIMED) {
            habitCompletions.sumOf { it.value.coerceAtLeast(0).toLong() }
        } else {
            0L
        }

        val earliestCompletionEpoch = habitCompletions.minOfOrNull { it.epochDay }
        val startEpoch = minOf(habit.createdAtEpochDay, earliestCompletionEpoch ?: habit.createdAtEpochDay)
            .coerceAtMost(todayEpoch)

        val completionRate = when (habit.scheduleType) {
            ScheduleType.DAILY,
            ScheduleType.WEEKDAYS -> {
                var scheduledCount = 0
                var metCount = 0
                var cursor = LocalDate.ofEpochDay(startEpoch)
                while (!cursor.isAfter(today)) {
                    if (habit.isScheduledOn(cursor.dayOfWeek)) {
                        scheduledCount++
                        if (cursor.toEpochDay() in metDays) {
                            metCount++
                        }
                    }
                    cursor = cursor.plusDays(1)
                }
                if (scheduledCount == 0) 0f else metCount.toFloat() / scheduledCount.toFloat()
            }
            ScheduleType.WEEKLY_TARGET -> {
                val firstWeekStart = ComputeStreakUseCase.weekStartFor(
                    LocalDate.ofEpochDay(startEpoch),
                    weekStartDay,
                )
                val currentWeekStart = ComputeStreakUseCase.weekStartFor(today, weekStartDay)
                val metCountsByWeek = HashMap<Long, Int>()
                for (epoch in metDays) {
                    val wk = ComputeStreakUseCase.weekStartFor(LocalDate.ofEpochDay(epoch), weekStartDay).toEpochDay()
                    metCountsByWeek[wk] = (metCountsByWeek[wk] ?: 0) + 1
                }
                var totalWeeks = 0
                var metWeeks = 0
                var wkCursor = firstWeekStart
                while (!wkCursor.isAfter(currentWeekStart)) {
                    totalWeeks++
                    if ((metCountsByWeek[wkCursor.toEpochDay()] ?: 0) >= habit.weeklyTarget) {
                        metWeeks++
                    }
                    wkCursor = wkCursor.plusWeeks(1)
                }
                if (totalWeeks == 0) 0f else metWeeks.toFloat() / totalWeeks.toFloat()
            }
        }

        val heatmapLevels = buildMap {
            for (completion in habitCompletions) {
                val date = LocalDate.ofEpochDay(completion.epochDay)
                val level = intensityLevelFor(habit, completion.value)
                if (level > 0) {
                    put(date, level)
                }
            }
        }

        return HabitDetailStats(
            habitId = habit.id,
            streakInfo = streakInfo,
            totalMetDays = metDays.size,
            totalStudyMinutes = totalStudyMinutes,
            completionRate = completionRate.coerceIn(0f, 1f),
            heatmapLevelsByDate = heatmapLevels,
        )
    }

    fun buildOverviewStats(
        habits: List<Habit>,
        completions: List<Completion>,
        today: LocalDate,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
        filterHabitId: String? = null,
        barDaysCount: Int = 7,
        trendWeeksCount: Int = 8,
        heatmapWeeksCount: Int = 20,
    ): HabitStats {
        val todayEpoch = today.toEpochDay()
        val activeHabits = habits.filter { !it.archived }
        val targetHabits = if (filterHabitId != null) {
            habits.filter { it.id == filterHabitId }
        } else {
            activeHabits
        }

        val targetHabitIds = targetHabits.map { it.id }.toSet()
        val scopedCompletions = completions.filter {
            it.habitId in targetHabitIds && it.epochDay <= todayEpoch
        }
        val completionsByHabitAndDay = scopedCompletions.associateBy { it.habitId to it.epochDay }
        val habitsById = targetHabits.associateBy { it.id }

        val bestActiveStreak = targetHabits.maxOfOrNull { habit ->
            val habitCompletions = scopedCompletions.filter { it.habitId == habit.id }
            computeStreakUseCase(habit, habitCompletions, today, weekStartDay).currentStreak
        } ?: 0

        val currentWeekStart = ComputeStreakUseCase.weekStartFor(today, weekStartDay)
        val currentWeekStartEpoch = currentWeekStart.toEpochDay()

        val totalStudyMinutesThisWeek = scopedCompletions
            .asSequence()
            .filter { it.epochDay >= currentWeekStartEpoch && habitsById[it.habitId]?.type == HabitType.TIMED }
            .sumOf { it.value.coerceAtLeast(0).toLong() }

        val totalStudyMinutesAllTime = scopedCompletions
            .asSequence()
            .filter { habitsById[it.habitId]?.type == HabitType.TIMED }
            .sumOf { it.value.coerceAtLeast(0).toLong() }

        val weeklyRate = computeRangeCompletionRate(
            habits = targetHabits,
            completionsByHabitAndDay = completionsByHabitAndDay,
            startDate = today.minusDays(6),
            endDate = today,
        )
        val monthlyRate = computeRangeCompletionRate(
            habits = targetHabits,
            completionsByHabitAndDay = completionsByHabitAndDay,
            startDate = today.minusDays(29),
            endDate = today,
        )

        val safeBarDays = barDaysCount.coerceAtLeast(1)
        val dailyStudyMinutes = List(safeBarDays) { index ->
            val date = today.minusDays((safeBarDays - 1 - index).toLong())
            val epoch = date.toEpochDay()
            val minutes = scopedCompletions
                .asSequence()
                .filter { it.epochDay == epoch && habitsById[it.habitId]?.type == HabitType.TIMED }
                .sumOf { it.value.coerceAtLeast(0) }
            DailyStudyPoint(date = date, minutes = minutes)
        }

        val safeTrendWeeks = trendWeeksCount.coerceAtLeast(1)
        val weeklyTrend = List(safeTrendWeeks) { index ->
            val wkStart = currentWeekStart.minusWeeks((safeTrendWeeks - 1 - index).toLong())
            val wkEnd = minOf(today, wkStart.plusDays(6))
            val (metCount, scheduledCount) = countMetAndScheduled(
                habits = targetHabits,
                completionsByHabitAndDay = completionsByHabitAndDay,
                startDate = wkStart,
                endDate = wkEnd,
            )
            val rate = if (scheduledCount == 0) 0f else metCount.toFloat() / scheduledCount.toFloat()
            WeeklyTrendPoint(
                weekStartDate = wkStart,
                completionRate = rate.coerceIn(0f, 1f),
                metCount = metCount,
                scheduledCount = scheduledCount,
            )
        }

        val safeHeatmapWeeks = heatmapWeeksCount.coerceAtLeast(1)
        val heatmapStart = currentWeekStart.minusWeeks((safeHeatmapWeeks - 1).toLong())
        val heatmapLevels = buildOverviewHeatmapLevels(
            habits = targetHabits,
            completionsByHabitAndDay = completionsByHabitAndDay,
            startDate = heatmapStart,
            endDate = today,
        )

        return HabitStats(
            filterHabitId = filterHabitId,
            weeklyCompletionRate = weeklyRate,
            monthlyCompletionRate = monthlyRate,
            totalStudyMinutesThisWeek = totalStudyMinutesThisWeek,
            totalStudyMinutesAllTime = totalStudyMinutesAllTime,
            bestActiveStreak = bestActiveStreak,
            dailyStudyMinutes = dailyStudyMinutes,
            weeklyCompletionTrend = weeklyTrend,
            heatmapLevelsByDate = heatmapLevels,
        )
    }

    private fun computeRangeCompletionRate(
        habits: List<Habit>,
        completionsByHabitAndDay: Map<Pair<String, Long>, Completion>,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Float {
        val (metCount, scheduledCount) = countMetAndScheduled(
            habits = habits,
            completionsByHabitAndDay = completionsByHabitAndDay,
            startDate = startDate,
            endDate = endDate,
        )
        return if (scheduledCount == 0) 0f else (metCount.toFloat() / scheduledCount.toFloat()).coerceIn(0f, 1f)
    }

    private fun countMetAndScheduled(
        habits: List<Habit>,
        completionsByHabitAndDay: Map<Pair<String, Long>, Completion>,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Pair<Int, Int> {
        if (habits.isEmpty() || startDate.isAfter(endDate)) return 0 to 0
        var metCount = 0
        var scheduledCount = 0
        var cursor = startDate
        while (!cursor.isAfter(endDate)) {
            val epoch = cursor.toEpochDay()
            for (habit in habits) {
                if (epoch < habit.createdAtEpochDay) continue
                val countsAsScheduled = when (habit.scheduleType) {
                    ScheduleType.DAILY -> true
                    ScheduleType.WEEKDAYS -> habit.isScheduledOn(cursor.dayOfWeek)
                    ScheduleType.WEEKLY_TARGET -> false
                }
                if (countsAsScheduled) {
                    scheduledCount++
                    val completion = completionsByHabitAndDay[habit.id to epoch]
                    if (completion != null && habit.isMetByValue(completion.value)) {
                        metCount++
                    }
                } else if (habit.scheduleType == ScheduleType.WEEKLY_TARGET) {
                    // Include weekly-target logs as positive progress against expected daily cadence
                    val completion = completionsByHabitAndDay[habit.id to epoch]
                    if (completion != null && habit.isMetByValue(completion.value)) {
                        metCount++
                        scheduledCount++
                    }
                }
            }
            cursor = cursor.plusDays(1)
        }
        return metCount to scheduledCount
    }

    private fun buildOverviewHeatmapLevels(
        habits: List<Habit>,
        completionsByHabitAndDay: Map<Pair<String, Long>, Completion>,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Map<LocalDate, Int> {
        if (habits.isEmpty()) return emptyMap()
        if (habits.size == 1) {
            val single = habits.first()
            return buildMap {
                var cursor = startDate
                while (!cursor.isAfter(endDate)) {
                    val completion = completionsByHabitAndDay[single.id to cursor.toEpochDay()]
                    if (completion != null) {
                        val level = intensityLevelFor(single, completion.value)
                        if (level > 0) put(cursor, level)
                    }
                    cursor = cursor.plusDays(1)
                }
            }
        }

        return buildMap {
            var cursor = startDate
            while (!cursor.isAfter(endDate)) {
                val epoch = cursor.toEpochDay()
                var dueOrLogged = 0
                var met = 0
                for (habit in habits) {
                    val completion = completionsByHabitAndDay[habit.id to epoch]
                    val isMet = completion != null && habit.isMetByValue(completion.value)
                    val isDue = habit.scheduleType != ScheduleType.WEEKLY_TARGET &&
                        habit.isScheduledOn(cursor.dayOfWeek) &&
                        epoch >= habit.createdAtEpochDay
                    if (isDue || isMet) {
                        dueOrLogged++
                        if (isMet) met++
                    }
                }
                if (met > 0 && dueOrLogged > 0) {
                    val ratio = met.toFloat() / dueOrLogged.toFloat()
                    val level = when {
                        ratio >= 0.99f -> 4
                        ratio >= 0.66f -> 3
                        ratio >= 0.33f -> 2
                        else -> 1
                    }
                    put(cursor, level)
                }
                cursor = cursor.plusDays(1)
            }
        }
    }

    private fun intensityLevelFor(habit: Habit, value: Int): Int = when (habit.type) {
        HabitType.CHECK -> if (value >= 1) 4 else 0
        HabitType.TIMED -> {
            if (value <= 0) {
                0
            } else {
                val ratio = value.toFloat() / habit.dailyGoalMinutes.coerceAtLeast(1).toFloat()
                val pct = (ratio * 100f).roundToInt()
                when {
                    pct >= 100 -> 4
                    pct >= 67 -> 3
                    pct >= 34 -> 2
                    else -> 1
                }
            }
        }
    }
}
