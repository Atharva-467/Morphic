package com.morphic.habittracker.data.repo

import androidx.room.withTransaction
import com.morphic.habittracker.data.db.AppDatabase
import com.morphic.habittracker.data.db.dao.CompletionDao
import com.morphic.habittracker.data.db.dao.HabitDao
import com.morphic.habittracker.data.db.dao.ReminderTimeDao
import com.morphic.habittracker.data.db.toDomain
import com.morphic.habittracker.data.db.toEntity
import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.ReminderTime
import com.morphic.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val habitDao: HabitDao,
    private val completionDao: CompletionDao,
    private val reminderTimeDao: ReminderTimeDao,
) : HabitRepository {

    override fun observeActiveHabits(): Flow<List<Habit>> =
        habitDao.observeActiveHabits().map { list -> list.map { it.toDomain() } }

    override fun observeAllHabits(): Flow<List<Habit>> =
        habitDao.observeAllHabits().map { list -> list.map { it.toDomain() } }

    override fun observeHabitById(habitId: String): Flow<Habit?> =
        habitDao.observeHabitById(habitId).map { it?.toDomain() }

    override suspend fun getHabitById(habitId: String): Habit? =
        habitDao.getHabitById(habitId)?.toDomain()

    override suspend fun getAllHabitsOnce(): List<Habit> =
        habitDao.getAllHabitsOnce().map { it.toDomain() }

    override suspend fun upsertHabit(habit: Habit) {
        habitDao.upsertHabit(habit.toEntity())
    }

    override suspend fun saveHabitWithReminders(habit: Habit, reminders: List<ReminderTime>) {
        database.withTransaction {
            habitDao.upsertHabit(habit.toEntity())
            val existingReminders = reminderTimeDao.getByHabitOnce(habit.id)
            val incomingIds = reminders.mapNotNull { it.id.takeIf { id -> id > 0L } }.toSet()

            for (existing in existingReminders) {
                if (existing.id !in incomingIds) {
                    reminderTimeDao.deleteById(existing.id)
                }
            }

            if (reminders.isNotEmpty()) {
                val normalized = reminders.map { it.copy(habitId = habit.id).toEntity() }
                reminderTimeDao.upsertAll(normalized)
            }
        }
    }

    override suspend fun setHabitArchived(habitId: String, archived: Boolean) {
        habitDao.setArchived(habitId, archived)
    }

    override suspend fun deleteHabit(habitId: String) {
        habitDao.deleteHabitById(habitId)
    }

    override fun observeCompletionsForHabit(habitId: String): Flow<List<Completion>> =
        completionDao.observeByHabit(habitId).map { list -> list.map { it.toDomain() } }

    override fun observeCompletionsInRange(
        startEpochDay: Long,
        endEpochDay: Long,
    ): Flow<List<Completion>> =
        completionDao.observeInRange(startEpochDay, endEpochDay)
            .map { list -> list.map { it.toDomain() } }

    override fun observeAllCompletions(): Flow<List<Completion>> =
        completionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllCompletionsOnce(): List<Completion> =
        completionDao.getAllOnce().map { it.toDomain() }

    override suspend fun getCompletion(habitId: String, epochDay: Long): Completion? =
        completionDao.getByHabitAndDay(habitId, epochDay)?.toDomain()

    override suspend fun upsertCompletion(
        habitId: String,
        epochDay: Long,
        value: Int,
        note: String?,
    ) {
        completionDao.upsertByHabitAndDay(
            habitId = habitId,
            epochDay = epochDay,
            value = value,
            note = note,
        )
    }

    override suspend fun deleteCompletion(habitId: String, epochDay: Long) {
        completionDao.deleteByHabitAndDay(habitId, epochDay)
    }

    override fun observeRemindersForHabit(habitId: String): Flow<List<ReminderTime>> =
        reminderTimeDao.observeByHabit(habitId).map { list -> list.map { it.toDomain() } }

    override suspend fun getAllRemindersOnce(): List<ReminderTime> =
        reminderTimeDao.getAllOnce().map { it.toDomain() }

    override suspend fun getEnabledRemindersForActiveHabits(): List<ReminderTime> =
        reminderTimeDao.getEnabledForActiveHabits().map { it.toDomain() }

    override suspend fun upsertReminder(reminder: ReminderTime): Long =
        reminderTimeDao.upsert(reminder.toEntity())

    override suspend fun setReminderEnabled(reminderId: Long, enabled: Boolean) {
        reminderTimeDao.setEnabled(reminderId, enabled)
    }

    override suspend fun deleteReminder(reminderId: Long) {
        reminderTimeDao.deleteById(reminderId)
    }

    override suspend fun replaceAllData(
        habits: List<Habit>,
        completions: List<Completion>,
        reminders: List<ReminderTime>,
    ) {
        database.withTransaction {
            reminderTimeDao.deleteAllReminders()
            completionDao.deleteAllCompletions()
            habitDao.deleteAllHabits()

            habitDao.upsertHabits(habits.map { it.toEntity() })
            val validHabitIds = habits.map { it.id }.toSet()

            for (completion in completions) {
                if (completion.habitId in validHabitIds) {
                    completionDao.upsertByHabitAndDay(
                        habitId = completion.habitId,
                        epochDay = completion.epochDay,
                        value = completion.value,
                        note = completion.note,
                    )
                }
            }

            val validReminders = reminders
                .filter { it.habitId in validHabitIds }
                .map { it.copy(id = 0L).toEntity() }
            if (validReminders.isNotEmpty()) {
                reminderTimeDao.upsertAll(validReminders)
            }
        }
    }

    override suspend fun mergeBackupData(
        habits: List<Habit>,
        completions: List<Completion>,
        reminders: List<ReminderTime>,
    ) {
        database.withTransaction {
            habitDao.upsertHabits(habits.map { it.toEntity() })
            val knownHabitIds = habitDao.getAllHabitsOnce().map { it.id }.toSet()

            for (incoming in completions) {
                if (incoming.habitId !in knownHabitIds) continue
                val existing = completionDao.getByHabitAndDay(incoming.habitId, incoming.epochDay)
                if (existing == null) {
                    completionDao.upsertByHabitAndDay(
                        habitId = incoming.habitId,
                        epochDay = incoming.epochDay,
                        value = incoming.value,
                        note = incoming.note,
                    )
                } else {
                    val mergedValue = maxOf(existing.value, incoming.value)
                    val mergedNote = incoming.note?.takeIf { it.isNotBlank() } ?: existing.note
                    completionDao.upsertByHabitAndDay(
                        habitId = incoming.habitId,
                        epochDay = incoming.epochDay,
                        value = mergedValue,
                        note = mergedNote,
                    )
                }
            }

            val existingKeys = reminderTimeDao.getAllOnce()
                .map { Triple(it.habitId, it.hour, it.minute) }
                .toMutableSet()

            val remindersToInsert = reminders
                .filter { it.habitId in knownHabitIds }
                .filter { existingKeys.add(Triple(it.habitId, it.hour, it.minute)) }
                .map { it.copy(id = 0L).toEntity() }

            if (remindersToInsert.isNotEmpty()) {
                reminderTimeDao.upsertAll(remindersToInsert)
            }
        }
    }
}
