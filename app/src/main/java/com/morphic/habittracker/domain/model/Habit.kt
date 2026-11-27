package com.morphic.habittracker.domain.model

import java.time.DayOfWeek

enum class HabitType {
    CHECK,
    TIMED,
}

enum class ScheduleType {
    DAILY,
    WEEKDAYS,
    WEEKLY_TARGET,
}

/**
 * Pure helper for 7-bit Monday..Sunday weekday bitmasks (bit 0 = Monday .. bit 6 = Sunday).
 */
object WeekdayMask {
    const val ALL_DAYS: Int = 0b1111111 // 127

    fun bitFor(dayOfWeek: DayOfWeek): Int = 1 shl (dayOfWeek.value - 1)

    fun contains(mask: Int, dayOfWeek: DayOfWeek): Boolean = (mask and bitFor(dayOfWeek)) != 0

    fun fromDays(days: Iterable<DayOfWeek>): Int {
        var mask = 0
        for (day in days) {
            mask = mask or bitFor(day)
        }
        return mask
    }

    fun toDays(mask: Int): Set<DayOfWeek> = DayOfWeek.entries.filterTo(linkedSetOf()) { day ->
        contains(mask, day)
    }
}

data class Habit(
    val id: String,
    val name: String,
    val type: HabitType,
    val colorArgb: Long,
    val iconKey: String,
    val scheduleType: ScheduleType,
    val weekdayMask: Int,
    val weeklyTarget: Int,
    val dailyGoalMinutes: Int,
    val archived: Boolean,
    val createdAtEpochDay: Long,
) {
    init {
        require(name.isNotBlank()) { "Habit name cannot be blank" }
        require(dailyGoalMinutes > 0) { "dailyGoalMinutes must be > 0, got $dailyGoalMinutes" }
        require(weeklyTarget in 1..7) { "weeklyTarget must be in 1..7, got $weeklyTarget" }
    }

    fun isScheduledOn(dayOfWeek: DayOfWeek): Boolean = when (scheduleType) {
        ScheduleType.DAILY -> true
        ScheduleType.WEEKDAYS -> WeekdayMask.contains(weekdayMask, dayOfWeek)
        ScheduleType.WEEKLY_TARGET -> true
    }

    fun isMetByValue(value: Int): Boolean = when (type) {
        HabitType.CHECK -> value >= 1
        HabitType.TIMED -> value >= dailyGoalMinutes
    }
}
