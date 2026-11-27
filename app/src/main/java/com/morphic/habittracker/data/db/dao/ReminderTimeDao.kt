package com.morphic.habittracker.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.morphic.habittracker.data.db.entities.ReminderTimeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderTimeDao {

    @Query("SELECT * FROM reminder_times WHERE habitId = :habitId ORDER BY hour ASC, minute ASC")
    fun observeByHabit(habitId: String): Flow<List<ReminderTimeEntity>>

    @Query("SELECT * FROM reminder_times WHERE habitId = :habitId ORDER BY hour ASC, minute ASC")
    suspend fun getByHabitOnce(habitId: String): List<ReminderTimeEntity>

    @Query("SELECT * FROM reminder_times ORDER BY habitId ASC, hour ASC, minute ASC")
    suspend fun getAllOnce(): List<ReminderTimeEntity>

    @Query(
        """
        SELECT reminder_times.* FROM reminder_times
        INNER JOIN habits ON habits.id = reminder_times.habitId
        WHERE habits.archived = 0 AND reminder_times.enabled = 1
        ORDER BY reminder_times.hour ASC, reminder_times.minute ASC
        """
    )
    suspend fun getEnabledForActiveHabits(): List<ReminderTimeEntity>

    @Upsert
    suspend fun upsert(reminder: ReminderTimeEntity): Long

    @Upsert
    suspend fun upsertAll(reminders: List<ReminderTimeEntity>)

    @Query("UPDATE reminder_times SET enabled = :enabled WHERE id = :reminderId")
    suspend fun setEnabled(reminderId: Long, enabled: Boolean)

    @Query("DELETE FROM reminder_times WHERE id = :reminderId")
    suspend fun deleteById(reminderId: Long)

    @Query("DELETE FROM reminder_times WHERE habitId = :habitId")
    suspend fun deleteByHabitId(habitId: String)

    @Query("DELETE FROM reminder_times")
    suspend fun deleteAllReminders()
}
