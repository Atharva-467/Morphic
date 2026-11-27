package com.morphic.habittracker.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.morphic.habittracker.data.db.entities.CompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY epochDay DESC")
    fun observeByHabit(habitId: String): Flow<List<CompletionEntity>>

    @Query(
        "SELECT * FROM completions WHERE epochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY epochDay ASC"
    )
    fun observeInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<CompletionEntity>>

    @Query("SELECT * FROM completions ORDER BY epochDay DESC")
    fun observeAll(): Flow<List<CompletionEntity>>

    @Query("SELECT * FROM completions ORDER BY epochDay ASC")
    suspend fun getAllOnce(): List<CompletionEntity>

    @Query("SELECT * FROM completions WHERE habitId = :habitId AND epochDay = :epochDay LIMIT 1")
    suspend fun getByHabitAndDay(habitId: String, epochDay: Long): CompletionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(completion: CompletionEntity): Long

    @Update
    suspend fun update(completion: CompletionEntity)

    @Transaction
    suspend fun upsertByHabitAndDay(
        habitId: String,
        epochDay: Long,
        value: Int,
        note: String?,
    ) {
        val existing = getByHabitAndDay(habitId, epochDay)
        if (existing != null) {
            update(existing.copy(value = value, note = note))
        } else {
            insert(
                CompletionEntity(
                    habitId = habitId,
                    epochDay = epochDay,
                    value = value,
                    note = note,
                )
            )
        }
    }

    @Query("DELETE FROM completions WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun deleteByHabitAndDay(habitId: String, epochDay: Long)

    @Query("DELETE FROM completions")
    suspend fun deleteAllCompletions()
}
