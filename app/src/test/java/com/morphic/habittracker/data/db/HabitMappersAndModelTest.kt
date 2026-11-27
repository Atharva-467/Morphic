package com.morphic.habittracker.data.db

import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ReminderTime
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.WeekdayMask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek

class HabitMappersAndModelTest {

    @Test
    fun weekdayMaskRoundTripsSelectedDays() {
        val days = listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        val mask = WeekdayMask.fromDays(days)

        assertTrue(WeekdayMask.contains(mask, DayOfWeek.MONDAY))
        assertFalse(WeekdayMask.contains(mask, DayOfWeek.TUESDAY))
        assertTrue(WeekdayMask.contains(mask, DayOfWeek.WEDNESDAY))
        assertEquals(days.toSet(), WeekdayMask.toDays(mask))
    }

    @Test
    fun habitEntityMapperRoundTripsAllFields() {
        val habit = Habit(
            id = "uuid-123",
            name = "Algorithms",
            type = HabitType.TIMED,
            colorArgb = 0xFF4A5BD6,
            iconKey = "code",
            scheduleType = ScheduleType.WEEKDAYS,
            weekdayMask = WeekdayMask.fromDays(listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)),
            weeklyTarget = 2,
            dailyGoalMinutes = 45,
            archived = false,
            createdAtEpochDay = 20_000L,
        )

        assertEquals(habit, habit.toEntity().toDomain())
        assertTrue(habit.isScheduledOn(DayOfWeek.MONDAY))
        assertFalse(habit.isScheduledOn(DayOfWeek.SUNDAY))
        assertFalse(habit.isMetByValue(44))
        assertTrue(habit.isMetByValue(45))
    }

    @Test
    fun completionAndReminderMappersRoundTrip() {
        val completion = Completion(id = 7L, habitId = "uuid-123", epochDay = 20_010L, value = 1, note = "Done")
        val reminder = ReminderTime(id = 3L, habitId = "uuid-123", hour = 21, minute = 30, enabled = true)

        assertEquals(completion, completion.toEntity().toDomain())
        assertEquals(reminder, reminder.toEntity().toDomain())
    }
}
