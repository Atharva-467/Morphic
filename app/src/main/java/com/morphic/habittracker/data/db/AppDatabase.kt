package com.morphic.habittracker.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.morphic.habittracker.data.db.converters.RoomConverters
import com.morphic.habittracker.data.db.dao.CompletionDao
import com.morphic.habittracker.data.db.dao.HabitDao
import com.morphic.habittracker.data.db.dao.ReminderTimeDao
import com.morphic.habittracker.data.db.entities.CompletionEntity
import com.morphic.habittracker.data.db.entities.HabitEntity
import com.morphic.habittracker.data.db.entities.ReminderTimeEntity

@Database(
    entities = [
        HabitEntity::class,
        CompletionEntity::class,
        ReminderTimeEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun completionDao(): CompletionDao
    abstract fun reminderTimeDao(): ReminderTimeDao

    companion object {
        const val DATABASE_NAME: String = "morphic_database"
    }
}
