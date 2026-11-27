package com.morphic.habittracker.data.db

import com.morphic.habittracker.data.db.entities.CompletionEntity
import com.morphic.habittracker.data.db.entities.HabitEntity
import com.morphic.habittracker.data.db.entities.ReminderTimeEntity
import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.ReminderTime

fun HabitEntity.toDomain(): Habit = Habit(
    id = id,
    name = name,
    type = type,
    colorArgb = colorArgb,
    iconKey = iconKey,
    scheduleType = scheduleType,
    weekdayMask = weekdayMask,
    weeklyTarget = weeklyTarget,
    dailyGoalMinutes = dailyGoalMinutes,
    archived = archived,
    createdAtEpochDay = createdAtEpochDay,
)

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    name = name,
    type = type,
    colorArgb = colorArgb,
    iconKey = iconKey,
    scheduleType = scheduleType,
    weekdayMask = weekdayMask,
    weeklyTarget = weeklyTarget,
    dailyGoalMinutes = dailyGoalMinutes,
    archived = archived,
    createdAtEpochDay = createdAtEpochDay,
)

fun CompletionEntity.toDomain(): Completion = Completion(
    id = id,
    habitId = habitId,
    epochDay = epochDay,
    value = value,
    note = note,
)

fun Completion.toEntity(): CompletionEntity = CompletionEntity(
    id = id,
    habitId = habitId,
    epochDay = epochDay,
    value = value,
    note = note,
)

fun ReminderTimeEntity.toDomain(): ReminderTime = ReminderTime(
    id = id,
    habitId = habitId,
    hour = hour,
    minute = minute,
    enabled = enabled,
)

fun ReminderTime.toEntity(): ReminderTimeEntity = ReminderTimeEntity(
    id = id,
    habitId = habitId,
    hour = hour,
    minute = minute,
    enabled = enabled,
)
