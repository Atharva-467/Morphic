package com.morphic.habittracker.domain.usecase

import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.StreakPolicy
import com.morphic.habittracker.domain.model.StreakUnit
import com.morphic.habittracker.domain.model.WeekdayMask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class ComputeStreakUseCaseTest {

    private val useCase = ComputeStreakUseCase()

    private fun dailyHabit(
        id: String = "daily-1",
        type: HabitType = HabitType.CHECK,
        goalMinutes: Int = 1,
        createdAt: LocalDate = LocalDate.of(2026, 11, 1),
    ) = Habit(
        id = id,
        name = "Daily Habit",
        type = type,
        colorArgb = 0xFF4A5BD6,
        iconKey = "code",
        scheduleType = ScheduleType.DAILY,
        weekdayMask = WeekdayMask.ALL_DAYS,
        weeklyTarget = 7,
        dailyGoalMinutes = goalMinutes,
        archived = false,
        createdAtEpochDay = createdAt.toEpochDay(),
    )

    private fun weekdayHabit(
        days: List<DayOfWeek>,
        createdAt: LocalDate = LocalDate.of(2026, 11, 1),
    ) = Habit(
        id = "weekday-1",
        name = "MWF Habit",
        type = HabitType.CHECK,
        colorArgb = 0xFF00897B,
        iconKey = "run",
        scheduleType = ScheduleType.WEEKDAYS,
        weekdayMask = WeekdayMask.fromDays(days),
        weeklyTarget = days.size.coerceIn(1, 7),
        dailyGoalMinutes = 1,
        archived = false,
        createdAtEpochDay = createdAt.toEpochDay(),
    )

    private fun weeklyTargetHabit(
        target: Int,
        createdAt: LocalDate = LocalDate.of(2025, 12, 1),
    ) = Habit(
        id = "weekly-1",
        name = "Weekly Target",
        type = HabitType.CHECK,
        colorArgb = 0xFFE8634A,
        iconKey = "book",
        scheduleType = ScheduleType.WEEKLY_TARGET,
        weekdayMask = WeekdayMask.ALL_DAYS,
        weeklyTarget = target,
        dailyGoalMinutes = 1,
        archived = false,
        createdAtEpochDay = createdAt.toEpochDay(),
    )

    private fun completion(habitId: String, date: LocalDate, value: Int = 1) = Completion(
        habitId = habitId,
        epochDay = date.toEpochDay(),
        value = value,
    )

    @Test
    fun `skipped non-scheduled weekend days do not break MWF weekday streak`() {
        val habit = weekdayHabit(listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY))
        // Mon Nov 16, Wed Nov 18, Fri Nov 20, Mon Nov 23, Wed Nov 25, Fri Nov 27
        val dates = listOf(
            LocalDate.of(2026, 11, 16),
            LocalDate.of(2026, 11, 18),
            LocalDate.of(2026, 11, 20),
            LocalDate.of(2026, 11, 23),
            LocalDate.of(2026, 11, 25),
            LocalDate.of(2026, 11, 27),
        )
        val completions = dates.map { completion(habit.id, it) }

        // Today is Saturday Nov 28 (non-scheduled) -> streak remains 6
        val saturdayResult = useCase(habit, completions, today = LocalDate.of(2026, 11, 28))
        assertEquals(6, saturdayResult.currentStreak)
        assertEquals(6, saturdayResult.longestStreak)
        assertEquals(StreakUnit.DAYS, saturdayResult.unit)
    }

    @Test
    fun `today incomplete keeps streak alive while yesterday missed resets current streak to zero`() {
        val habit = dailyHabit(createdAt = LocalDate.of(2026, 11, 20))
        val today = LocalDate.of(2026, 11, 28)

        // Met Nov 24, 25, 26, 27; Nov 28 (today) incomplete -> streak stays 4
        val aliveCompletions = listOf(24, 25, 26, 27).map {
            completion(habit.id, LocalDate.of(2026, 11, it))
        }
        val aliveResult = useCase(habit, aliveCompletions, today = today)
        assertEquals(4, aliveResult.currentStreak)
        assertFalse(aliveResult.isMetToday)

        // Met Nov 24, 25, 26; missed Nov 27 (yesterday) -> current streak resets to 0, longest = 3
        val brokenCompletions = listOf(24, 25, 26).map {
            completion(habit.id, LocalDate.of(2026, 11, it))
        }
        val brokenResult = useCase(habit, brokenCompletions, today = today)
        assertEquals(0, brokenResult.currentStreak)
        assertEquals(3, brokenResult.longestStreak)
    }

    @Test
    fun `backfilled historical completion bridges two separate streaks`() {
        val habit = dailyHabit(createdAt = LocalDate.of(2026, 11, 1))
        val today = LocalDate.of(2026, 11, 10)

        // Streak A: Nov 3, 4, 5. Gap on Nov 6. Streak B: Nov 7, 8, 9, 10.
        val initial = listOf(3, 4, 5, 7, 8, 9, 10).map {
            completion(habit.id, LocalDate.of(2026, 11, it))
        }
        val beforeBackfill = useCase(habit, initial, today = today)
        assertEquals(4, beforeBackfill.currentStreak)
        assertEquals(4, beforeBackfill.longestStreak)

        // Backfill Nov 6 -> bridges into single 8-day streak
        val bridged = initial + completion(habit.id, LocalDate.of(2026, 11, 6))
        val afterBackfill = useCase(habit, bridged, today = today)
        assertEquals(8, afterBackfill.currentStreak)
        assertEquals(8, afterBackfill.longestStreak)
    }

    @Test
    fun `completions logged earlier than createdAtEpochDay are included in streaks`() {
        val createdMidStreak = LocalDate.of(2026, 11, 25)
        val habit = dailyHabit(createdAt = createdMidStreak)
        val today = LocalDate.of(2026, 11, 28)

        val completions = listOf(22, 23, 24, 25, 26, 27, 28).map {
            completion(habit.id, LocalDate.of(2026, 11, it))
        }
        val result = useCase(habit, completions, today = today)

        assertEquals(7, result.currentStreak)
        assertEquals(7, result.longestStreak)
    }

    @Test
    fun `weekly target streaks respect Monday vs Sunday week boundaries across year transition`() {
        // Target = 2 days per week
        val habit = weeklyTargetHabit(target = 2, createdAt = LocalDate.of(2025, 12, 15))
        // Dec 2025 -> Jan 2026 boundary:
        // Sat Dec 27 2025, Sun Dec 28 2025, Mon Dec 29 2025, Thu Jan 1 2026, Sat Jan 3 2026, Mon Jan 5 2026
        val completions = listOf(
            LocalDate.of(2025, 12, 22), // Mon
            LocalDate.of(2025, 12, 27), // Sat
            LocalDate.of(2025, 12, 28), // Sun
            LocalDate.of(2026, 1, 1),   // Thu
            LocalDate.of(2026, 1, 5),   // Mon (in-progress week)
        ).map { completion(habit.id, it) }

        val today = LocalDate.of(2026, 1, 6) // Tue Jan 6 2026

        // Under MONDAY week start:
        // Week 1 (Dec 22..28): Mon Dec 22 + Sat Dec 27 + Sun Dec 28 = 3 >= 2 (MET)
        // Week 2 (Dec 29..Jan 4): Thu Jan 1 = 1 < 2 (NOT MET) -> breaks streak!
        // Current week (Jan 5..11): 1 < 2 (in progress) -> current streak = 0, longest = 1
        val mondayResult = useCase(habit, completions, today = today, weekStartDay = DayOfWeek.MONDAY)
        assertEquals(0, mondayResult.currentStreak)
        assertEquals(1, mondayResult.longestStreak)
        assertEquals(StreakUnit.WEEKS, mondayResult.unit)

        // Under SUNDAY week start:
        // Week 1 (Dec 21..27): Mon Dec 22 + Sat Dec 27 = 2 >= 2 (MET)
        // Week 2 (Dec 28..Jan 3): Sun Dec 28 + Thu Jan 1 = 2 >= 2 (MET)
        // Current week (Jan 4..10): Mon Jan 5 = 1 < 2 (in progress) -> current streak = 2, longest = 2!
        val sundayResult = useCase(habit, completions, today = today, weekStartDay = DayOfWeek.SUNDAY)
        assertEquals(2, sundayResult.currentStreak)
        assertEquals(2, sundayResult.longestStreak)
        assertEquals(1, sundayResult.currentPeriodCompletedCount)
        assertEquals(2, sundayResult.currentPeriodTargetCount)
    }

    @Test
    fun `timed habit requires meeting or exceeding dailyGoalMinutes`() {
        val habit = dailyHabit(
            type = HabitType.TIMED,
            goalMinutes = 45,
            createdAt = LocalDate.of(2026, 11, 24),
        )
        val today = LocalDate.of(2026, 11, 28)

        val completions = listOf(
            completion(habit.id, LocalDate.of(2026, 11, 24), value = 60), // exceeds goal
            completion(habit.id, LocalDate.of(2026, 11, 25), value = 44), // below goal -> does NOT count
            completion(habit.id, LocalDate.of(2026, 11, 26), value = 45), // exact goal
            completion(habit.id, LocalDate.of(2026, 11, 27), value = 90), // exceeds goal
            completion(habit.id, LocalDate.of(2026, 11, 28), value = 30), // below goal today (streak stays alive)
        )

        val result = useCase(habit, completions, today = today)
        assertEquals(2, result.currentStreak)
        assertEquals(2, result.longestStreak)
        assertFalse(result.isMetToday)
    }

    @Test
    fun `editing or deleting historical completion dynamically recalculates current and longest streak`() {
        val habit = dailyHabit(createdAt = LocalDate.of(2026, 11, 20))
        val today = LocalDate.of(2026, 11, 28)
        val fullRange = (21..28).map { completion(habit.id, LocalDate.of(2026, 11, it)) }

        assertEquals(8, useCase(habit, fullRange, today).currentStreak)

        // Delete Nov 25 -> splits into [21..24] (4d) and [26..28] (3d)
        val withDeleted = fullRange.filterNot { it.epochDay == LocalDate.of(2026, 11, 25).toEpochDay() }
        val afterDelete = useCase(habit, withDeleted, today)
        assertEquals(3, afterDelete.currentStreak)
        assertEquals(4, afterDelete.longestStreak)

        // Re-add Nov 25 -> recalculates back to 8
        val afterRestore = useCase(habit, withDeleted + completion(habit.id, LocalDate.of(2026, 11, 25)), today)
        assertEquals(8, afterRestore.currentStreak)
        assertEquals(8, afterRestore.longestStreak)
    }

    @Test
    fun `extensible StreakPolicy allows configuring grace day without rewriting engine`() {
        val habit = dailyHabit(createdAt = LocalDate.of(2026, 11, 20))
        val today = LocalDate.of(2026, 11, 28)
        // Met Nov 24, 25, missed 26, met 27, 28
        val completions = listOf(24, 25, 27, 28).map {
            completion(habit.id, LocalDate.of(2026, 11, it))
        }

        val strict = useCase(habit, completions, today, policy = StreakPolicy(graceScheduledDays = 0))
        assertEquals(2, strict.currentStreak)

        val oneGrace = useCase(habit, completions, today, policy = StreakPolicy(graceScheduledDays = 1))
        assertEquals(4, oneGrace.currentStreak)
        assertEquals(4, oneGrace.longestStreak)
    }
}
