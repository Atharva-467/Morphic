package com.morphic.habittracker.domain.usecase

import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.UserSettings
import com.morphic.habittracker.domain.model.WeekdayMask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class BuildStatsAndTodayUseCaseTest {

    private val computeStreakUseCase = ComputeStreakUseCase()
    private val buildStatsUseCase = BuildStatsUseCase(computeStreakUseCase)
    private val getTodayHabitsUseCase = GetTodayHabitsUseCase(computeStreakUseCase)

    private fun clockAt(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        zoneId: ZoneId,
    ): Clock {
        val instant = LocalDateTime.of(year, month, day, hour, minute)
            .atZone(zoneId)
            .toInstant()
        return Clock.fixed(instant, zoneId)
    }

    private fun sampleTimedHabit() = Habit(
        id = "dsa",
        name = "DSA Practice",
        type = HabitType.TIMED,
        colorArgb = 0xFF4A5BD6,
        iconKey = "code",
        scheduleType = ScheduleType.DAILY,
        weekdayMask = WeekdayMask.ALL_DAYS,
        weeklyTarget = 7,
        dailyGoalMinutes = 60,
        archived = false,
        createdAtEpochDay = LocalDate.of(2026, 11, 22).toEpochDay(),
    )

    private fun sampleCheckHabit() = Habit(
        id = "read",
        name = "Read 20 pages",
        type = HabitType.CHECK,
        colorArgb = 0xFF00897B,
        iconKey = "book",
        scheduleType = ScheduleType.WEEKLY_TARGET,
        weekdayMask = WeekdayMask.ALL_DAYS,
        weeklyTarget = 3,
        dailyGoalMinutes = 1,
        archived = false,
        createdAtEpochDay = LocalDate.of(2026, 11, 1).toEpochDay(),
    )

    @Test
    fun `getTodayHabits respects rolloverHour 03_59 vs 04_00`() {
        val zone = ZoneId.of("America/New_York")
        val timedHabit = sampleTimedHabit()
        val settings = UserSettings(dayRolloverHour = 4)

        val nov27Completion = Completion(
            habitId = timedHabit.id,
            epochDay = LocalDate.of(2026, 11, 27).toEpochDay(),
            value = 60,
        )

        // 03:59 AM on Nov 28 with rollover=4 -> logical date is still Nov 27
        val beforeRollover = getTodayHabitsUseCase(
            habits = listOf(timedHabit),
            completions = listOf(nov27Completion),
            clock = clockAt(2026, 11, 28, 3, 59, zone),
            settings = settings,
        )
        assertEquals(LocalDate.of(2026, 11, 27), beforeRollover.logicalToday)
        assertTrue(beforeRollover.isInRolloverWindow)
        assertEquals(1, beforeRollover.completedDueCount)
        assertEquals(60, beforeRollover.totalStudyMinutesToday)

        // 04:00 AM on Nov 28 -> advances to Nov 28, Nov 27 streak remains alive (1)
        val atRollover = getTodayHabitsUseCase(
            habits = listOf(timedHabit),
            completions = listOf(nov27Completion),
            clock = clockAt(2026, 11, 28, 4, 0, zone),
            settings = settings,
        )
        assertEquals(LocalDate.of(2026, 11, 28), atRollover.logicalToday)
        assertFalse(atRollover.isInRolloverWindow)
        assertEquals(0, atRollover.completedDueCount)
        assertEquals(1, atRollover.dueTodayItems.first().streakInfo.currentStreak)
    }

    @Test
    fun `dst spring forward and fall back dates do not shift calendar epochDay streaks`() {
        val zone = ZoneId.of("America/New_York")
        // US DST spring forward: 2026-03-08; fall back: 2026-11-01
        val springHabit = Habit(
            id = "dst-spring",
            name = "Morning Review",
            type = HabitType.CHECK,
            colorArgb = 0xFF4A5BD6,
            iconKey = "brain",
            scheduleType = ScheduleType.DAILY,
            weekdayMask = WeekdayMask.ALL_DAYS,
            weeklyTarget = 7,
            dailyGoalMinutes = 1,
            archived = false,
            createdAtEpochDay = LocalDate.of(2026, 3, 7).toEpochDay(),
        )
        val springCompletions = listOf(
            LocalDate.of(2026, 3, 7),
            LocalDate.of(2026, 3, 8),
            LocalDate.of(2026, 3, 9),
        ).map { Completion(habitId = springHabit.id, epochDay = it.toEpochDay(), value = 1) }

        val springSnapshot = getTodayHabitsUseCase(
            habits = listOf(springHabit),
            completions = springCompletions,
            clock = clockAt(2026, 3, 9, 8, 30, zone),
            settings = UserSettings(dayRolloverHour = 4),
        )
        assertEquals(3, springSnapshot.dueTodayItems.first().streakInfo.currentStreak)

        // Fall back: 2026-11-01 (25-hour day) at 01:30 AM and 04:00 AM
        val fallHabit = springHabit.copy(
            id = "dst-fall",
            createdAtEpochDay = LocalDate.of(2026, 10, 31).toEpochDay(),
        )
        val fallCompletions = listOf(
            LocalDate.of(2026, 10, 31),
            LocalDate.of(2026, 11, 1),
            LocalDate.of(2026, 11, 2),
        ).map { Completion(habitId = fallHabit.id, epochDay = it.toEpochDay(), value = 1) }

        val fallSnapshot = getTodayHabitsUseCase(
            habits = listOf(fallHabit),
            completions = fallCompletions,
            clock = clockAt(2026, 11, 2, 1, 30, zone),
            settings = UserSettings(dayRolloverHour = 4),
        )
        assertEquals(LocalDate.of(2026, 11, 1), fallSnapshot.logicalToday)
        assertEquals(2, fallSnapshot.dueTodayItems.first().streakInfo.currentStreak)
    }

    @Test
    fun `buildHabitDetailStats computes heatmap intensity levels and study totals`() {
        val habit = sampleTimedHabit() // goal = 60 min
        val today = LocalDate.of(2026, 11, 28)
        val completions = listOf(
            Completion(habitId = habit.id, epochDay = LocalDate.of(2026, 11, 25).toEpochDay(), value = 15), // 25% -> lvl 1
            Completion(habitId = habit.id, epochDay = LocalDate.of(2026, 11, 26).toEpochDay(), value = 30), // 50% -> lvl 2
            Completion(habitId = habit.id, epochDay = LocalDate.of(2026, 11, 27).toEpochDay(), value = 45), // 75% -> lvl 3
            Completion(habitId = habit.id, epochDay = LocalDate.of(2026, 11, 28).toEpochDay(), value = 75), // 125% -> lvl 4
        )

        val stats = buildStatsUseCase.buildHabitDetailStats(
            habit = habit,
            completions = completions,
            today = today,
            weekStartDay = DayOfWeek.MONDAY,
        )

        assertEquals(1, stats.heatmapLevelsByDate[LocalDate.of(2026, 11, 25)])
        assertEquals(2, stats.heatmapLevelsByDate[LocalDate.of(2026, 11, 26)])
        assertEquals(3, stats.heatmapLevelsByDate[LocalDate.of(2026, 11, 27)])
        assertEquals(4, stats.heatmapLevelsByDate[LocalDate.of(2026, 11, 28)])
        assertEquals(165L, stats.totalStudyMinutes)
        assertEquals(1, stats.totalMetDays) // only Nov 28 >= 60m
    }

    @Test
    fun `buildOverviewStats aggregates study minutes, bars, trends, and habit filters`() {
        val timedHabit = sampleTimedHabit()
        val weeklyHabit = sampleCheckHabit()
        val today = LocalDate.of(2026, 11, 28)
        val completions = listOf(
            Completion(habitId = timedHabit.id, epochDay = LocalDate.of(2026, 11, 26).toEpochDay(), value = 60),
            Completion(habitId = timedHabit.id, epochDay = LocalDate.of(2026, 11, 27).toEpochDay(), value = 60),
            Completion(habitId = timedHabit.id, epochDay = LocalDate.of(2026, 11, 28).toEpochDay(), value = 30),
            Completion(habitId = weeklyHabit.id, epochDay = LocalDate.of(2026, 11, 25).toEpochDay(), value = 1),
        )

        val overviewAll = buildStatsUseCase.buildOverviewStats(
            habits = listOf(timedHabit, weeklyHabit),
            completions = completions,
            today = today,
            weekStartDay = DayOfWeek.MONDAY,
            barDaysCount = 7,
            trendWeeksCount = 4,
            heatmapWeeksCount = 12,
        )

        assertEquals(150L, overviewAll.totalStudyMinutesThisWeek)
        assertEquals(150L, overviewAll.totalStudyMinutesAllTime)
        assertEquals(7, overviewAll.dailyStudyMinutes.size)
        assertEquals(30, overviewAll.dailyStudyMinutes.last().minutes)
        assertEquals(4, overviewAll.weeklyCompletionTrend.size)
        assertEquals(2, overviewAll.bestActiveStreak)

        val overviewWeeklyOnly = buildStatsUseCase.buildOverviewStats(
            habits = listOf(timedHabit, weeklyHabit),
            completions = completions,
            today = today,
            weekStartDay = DayOfWeek.MONDAY,
            filterHabitId = weeklyHabit.id,
        )
        assertEquals(0L, overviewWeeklyOnly.totalStudyMinutesAllTime)
        assertEquals(weeklyHabit.id, overviewWeeklyOnly.filterHabitId)
    }
}
