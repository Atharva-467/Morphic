package com.morphic.habittracker.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey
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
)
