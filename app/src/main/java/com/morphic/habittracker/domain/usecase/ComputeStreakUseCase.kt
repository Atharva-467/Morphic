package com.morphic.habittracker.domain.usecase

import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.StreakInfo
import com.morphic.habittracker.domain.model.StreakPolicy
import com.morphic.habittracker.domain.model.StreakUnit
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject

/**
 * Pure Kotlin streak engine with zero Android dependencies.
 */
class ComputeStreakUseCase @Inject constructor() {

    operator fun invoke(
        habit: Habit,
        completions: List<Completion>,
        today: LocalDate,
        weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
        policy: StreakPolicy = StreakPolicy(),
    ): StreakInfo {
        val todayEpoch = today.toEpochDay()
        val metEpochDays = completions
            .asSequence()
            .filter { it.habitId == habit.id && it.epochDay <= todayEpoch && habit.isMetByValue(it.value) }
            .map { it.epochDay }
            .toHashSet()

        return when (habit.scheduleType) {
            ScheduleType.DAILY,
            ScheduleType.WEEKDAYS -> computeDailyOrWeekdayStreak(
                habit = habit,
                metEpochDays = metEpochDays,
                today = today,
                policy = policy,
            )
            ScheduleType.WEEKLY_TARGET -> computeWeeklyTargetStreak(
                habit = habit,
                metEpochDays = metEpochDays,
                today = today,
                weekStartDay = weekStartDay,
                policy = policy,
            )
        }
    }

    private fun computeDailyOrWeekdayStreak(
        habit: Habit,
        metEpochDays: Set<Long>,
        today: LocalDate,
        policy: StreakPolicy,
    ): StreakInfo {
        if (habit.scheduleType == ScheduleType.WEEKDAYS && (habit.weekdayMask and 0b1111111) == 0) {
            return StreakInfo(
                currentStreak = 0,
                longestStreak = 0,
                unit = StreakUnit.DAYS,
                isMetToday = false,
                isCurrentPeriodMet = false,
                currentPeriodCompletedCount = 0,
                currentPeriodTargetCount = 1,
            )
        }

        val todayEpoch = today.toEpochDay()
        val isMetToday = todayEpoch in metEpochDays
        val earliestMetEpoch = metEpochDays.minOrNull()
        val lowerBoundEpoch = minOf(habit.createdAtEpochDay, earliestMetEpoch ?: habit.createdAtEpochDay)
            .coerceAtMost(todayEpoch)

        // Current streak: walk backward from today over scheduled days only.
        // If today is scheduled and incomplete, start counting from the previous scheduled day.
        var currentStreak = 0
        var graceRemaining = policy.graceScheduledDays
        var cursor = today
        var started = false

        while (cursor.toEpochDay() >= lowerBoundEpoch) {
            val cursorEpoch = cursor.toEpochDay()
            if (habit.isScheduledOn(cursor.dayOfWeek)) {
                val met = cursorEpoch in metEpochDays
                if (!started && cursorEpoch == todayEpoch && !met) {
                    // Today is still in progress: keep streak alive and inspect previous scheduled days.
                    started = true
                } else {
                    started = true
                    if (met) {
                        currentStreak++
                    } else if (graceRemaining > 0) {
                        graceRemaining--
                    } else {
                        break
                    }
                }
            }
            cursor = cursor.minusDays(1)
        }

        // Longest streak: chronological pass from lowerBoundEpoch through todayEpoch.
        var longestStreak = 0
        var runningStreak = 0
        var runningGrace = policy.graceScheduledDays
        var passDate = LocalDate.ofEpochDay(lowerBoundEpoch)
        while (!passDate.isAfter(today)) {
            if (habit.isScheduledOn(passDate.dayOfWeek)) {
                if (passDate.toEpochDay() in metEpochDays) {
                    runningStreak++
                    if (runningStreak > longestStreak) {
                        longestStreak = runningStreak
                    }
                } else if (runningGrace > 0) {
                    runningGrace--
                } else {
                    runningStreak = 0
                    runningGrace = policy.graceScheduledDays
                }
            }
            passDate = passDate.plusDays(1)
        }

        return StreakInfo(
            currentStreak = currentStreak,
            longestStreak = maxOf(longestStreak, currentStreak),
            unit = StreakUnit.DAYS,
            isMetToday = isMetToday,
            isCurrentPeriodMet = isMetToday,
            currentPeriodCompletedCount = if (isMetToday) 1 else 0,
            currentPeriodTargetCount = 1,
        )
    }

    private fun computeWeeklyTargetStreak(
        habit: Habit,
        metEpochDays: Set<Long>,
        today: LocalDate,
        weekStartDay: DayOfWeek,
        policy: StreakPolicy,
    ): StreakInfo {
        val todayEpoch = today.toEpochDay()
        val isMetToday = todayEpoch in metEpochDays
        val currentWeekStart = weekStartFor(today, weekStartDay)

        val metCountsByWeekStart = HashMap<Long, Int>()
        for (epochDay in metEpochDays) {
            val date = LocalDate.ofEpochDay(epochDay)
            val weekStartEpoch = weekStartFor(date, weekStartDay).toEpochDay()
            metCountsByWeekStart[weekStartEpoch] = (metCountsByWeekStart[weekStartEpoch] ?: 0) + 1
        }

        val currentWeekCount = metCountsByWeekStart[currentWeekStart.toEpochDay()] ?: 0
        val currentWeekMet = currentWeekCount >= habit.weeklyTarget

        val earliestMetEpoch = metEpochDays.minOrNull()
        val minHistoryDate = LocalDate.ofEpochDay(
            minOf(habit.createdAtEpochDay, earliestMetEpoch ?: habit.createdAtEpochDay)
                .coerceAtMost(todayEpoch)
        )
        val earliestWeekStart = weekStartFor(minHistoryDate, weekStartDay)

        // Current streak backward across weeks aligned to weekStartDay.
        var currentStreak = 0
        var graceRemaining = policy.graceScheduledDays
        var weekCursor = if (currentWeekMet) currentWeekStart else currentWeekStart.minusWeeks(1)

        while (!weekCursor.isBefore(earliestWeekStart)) {
            val count = metCountsByWeekStart[weekCursor.toEpochDay()] ?: 0
            if (count >= habit.weeklyTarget) {
                currentStreak++
            } else if (graceRemaining > 0) {
                graceRemaining--
            } else {
                break
            }
            weekCursor = weekCursor.minusWeeks(1)
        }

        // Longest streak chronological pass across aligned weeks.
        var longestStreak = 0
        var runningStreak = 0
        var runningGrace = policy.graceScheduledDays
        var passWeek = earliestWeekStart
        while (!passWeek.isAfter(currentWeekStart)) {
            val count = metCountsByWeekStart[passWeek.toEpochDay()] ?: 0
            if (count >= habit.weeklyTarget) {
                runningStreak++
                if (runningStreak > longestStreak) {
                    longestStreak = runningStreak
                }
            } else if (runningGrace > 0) {
                runningGrace--
            } else {
                runningStreak = 0
                runningGrace = policy.graceScheduledDays
            }
            passWeek = passWeek.plusWeeks(1)
        }

        return StreakInfo(
            currentStreak = currentStreak,
            longestStreak = maxOf(longestStreak, currentStreak),
            unit = StreakUnit.WEEKS,
            isMetToday = isMetToday,
            isCurrentPeriodMet = currentWeekMet,
            currentPeriodCompletedCount = currentWeekCount,
            currentPeriodTargetCount = habit.weeklyTarget,
        )
    }

    companion object {
        fun weekStartFor(date: LocalDate, weekStartDay: DayOfWeek): LocalDate {
            val delta = (date.dayOfWeek.value - weekStartDay.value + 7) % 7
            return date.minusDays(delta.toLong())
        }
    }
}
