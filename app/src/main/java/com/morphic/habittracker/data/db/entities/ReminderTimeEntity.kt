package com.morphic.habittracker.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminder_times",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["habitId"]),
    ],
)
data class ReminderTimeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val habitId: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
)
