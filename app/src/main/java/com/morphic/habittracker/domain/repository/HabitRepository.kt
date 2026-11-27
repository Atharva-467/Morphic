package com.morphic.habittracker.domain.repository

import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.ReminderTime
import kotlinx.coroutines.flow.Flow

interface HabitRepository {

    fun observeActiveHabits(): Flow<List<Habit>>

    fun observeAllHabits(): Flow<List<Habit>>

    fun observeHabitById(habitId: String): Flow<Habit?>

    suspend fun getHabitById(habitId: String): Habit?

    suspend fun getAllHabitsOnce(): List<Habit>

    suspend fun upsertHabit(habit: Habit)

    suspend fun saveHabitWithReminders(habit: Habit, reminders: List<ReminderTime>)

    suspend fun setHabitArchived(habitId: String, archived: Boolean)

    suspend fun deleteHabit(habitId: String)

    fun observeCompletionsForHabit(habitId: String): Flow<List<Completion>>

    fun observeCompletionsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<Completion>>

    fun observeAllCompletions(): Flow<List<Completion>>

    suspend fun getAllCompletionsOnce(): List<Completion>

    suspend fun getCompletion(habitId: String, epochDay: Long): Completion?

    suspend fun upsertCompletion(habitId: String, epochDay: Long, value: Int, note: String?)

    suspend fun deleteCompletion(habitId: String, epochDay: Long)

    fun observeRemindersForHabit(habitId: String): Flow<List<ReminderTime>>

    suspend fun getAllRemindersOnce(): List<ReminderTime>

    suspend fun getEnabledRemindersForActiveHabits(): List<ReminderTime>

    suspend fun upsertReminder(reminder: ReminderTime): Long

    suspend fun setReminderEnabled(reminderId: Long, enabled: Boolean)

    suspend fun deleteReminder(reminderId: Long)

    suspend fun replaceAllData(
        habits: List<Habit>,
        completions: List<Completion>,
        reminders: List<ReminderTime>,
    )

    suspend fun mergeBackupData(
        habits: List<Habit>,
        completions: List<Completion>,
        reminders: List<ReminderTime>,
    )
}
