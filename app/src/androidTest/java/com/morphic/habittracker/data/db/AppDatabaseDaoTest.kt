package com.morphic.habittracker.data.db

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.morphic.habittracker.data.db.dao.CompletionDao
import com.morphic.habittracker.data.db.dao.HabitDao
import com.morphic.habittracker.data.db.dao.ReminderTimeDao
import com.morphic.habittracker.data.db.entities.CompletionEntity
import com.morphic.habittracker.data.db.entities.HabitEntity
import com.morphic.habittracker.data.db.entities.ReminderTimeEntity
import com.morphic.habittracker.data.repo.HabitRepositoryImpl
import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ReminderTime
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.WeekdayMask
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var habitDao: HabitDao
    private lateinit var completionDao: CompletionDao
    private lateinit var reminderTimeDao: ReminderTimeDao
    private lateinit var repository: HabitRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        habitDao = database.habitDao()
        completionDao = database.completionDao()
        reminderTimeDao = database.reminderTimeDao()
        repository = HabitRepositoryImpl(database, habitDao, completionDao, reminderTimeDao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun sampleHabitEntity(
        id: String = "habit-1",
        name: String = "DSA Practice",
        archived: Boolean = false,
    ) = HabitEntity(
        id = id,
        name = name,
        type = HabitType.TIMED,
        colorArgb = 0xFF4A5BD6,
        iconKey = "code",
        scheduleType = ScheduleType.DAILY,
        weekdayMask = WeekdayMask.ALL_DAYS,
        weeklyTarget = 7,
        dailyGoalMinutes = 45,
        archived = archived,
        createdAtEpochDay = 20_000L,
    )

    @Test
    fun upsertHabit_preservesChildCompletionsAndReminders() = runBlocking {
        val habit = sampleHabitEntity()
        habitDao.upsertHabit(habit)
        completionDao.upsertByHabitAndDay(habit.id, 20_001L, 30, "Trees")
        reminderTimeDao.upsert(
            ReminderTimeEntity(habitId = habit.id, hour = 20, minute = 0, enabled = true)
        )

        // Updating the habit via @Upsert must NOT trigger ON DELETE CASCADE
        habitDao.upsertHabit(habit.copy(name = "DSA & Graphs", dailyGoalMinutes = 60))

        val loadedHabit = habitDao.getHabitById(habit.id)
        val loadedCompletion = completionDao.getByHabitAndDay(habit.id, 20_001L)
        val loadedReminders = reminderTimeDao.getByHabitOnce(habit.id)

        assertEquals("DSA & Graphs", loadedHabit?.name)
        assertNotNull(loadedCompletion)
        assertEquals(30, loadedCompletion?.value)
        assertEquals(1, loadedReminders.size)
    }

    @Test
    fun deletingHabit_cascadesToCompletionsAndReminders() = runBlocking {
        val habit = sampleHabitEntity()
        habitDao.upsertHabit(habit)
        completionDao.upsertByHabitAndDay(habit.id, 20_001L, 45, "DP")
        reminderTimeDao.upsert(
            ReminderTimeEntity(habitId = habit.id, hour = 9, minute = 0, enabled = true)
        )

        habitDao.deleteHabitById(habit.id)

        assertNull(habitDao.getHabitById(habit.id))
        assertNull(completionDao.getByHabitAndDay(habit.id, 20_001L))
        assertTrue(reminderTimeDao.getByHabitOnce(habit.id).isEmpty())
    }

    @Test
    fun completionUpsert_updatesExistingDayWithoutViolatingUniqueIndex() = runBlocking {
        val habit = sampleHabitEntity()
        habitDao.upsertHabit(habit)

        completionDao.upsertByHabitAndDay(habit.id, 20_005L, 20, "Part 1")
        completionDao.upsertByHabitAndDay(habit.id, 20_005L, 50, "Part 1 + 2")

        val all = completionDao.observeByHabit(habit.id).first()
        assertEquals(1, all.size)
        assertEquals(50, all.first().value)
        assertEquals("Part 1 + 2", all.first().note)
    }

    @Test(expected = SQLiteConstraintException::class)
    fun completionRawInsert_enforcesUniqueHabitIdAndEpochDay(): Unit = runBlocking {
        val habit = sampleHabitEntity()
        habitDao.upsertHabit(habit)

        completionDao.insert(CompletionEntity(habitId = habit.id, epochDay = 20_010L, value = 15))
        completionDao.insert(CompletionEntity(habitId = habit.id, epochDay = 20_010L, value = 30))
    }

    @Test
    fun enabledRemindersQuery_excludesArchivedHabitsAndDisabledReminders() = runBlocking {
        val activeHabit = sampleHabitEntity(id = "active", archived = false)
        val archivedHabit = sampleHabitEntity(id = "archived", archived = true)
        habitDao.upsertHabits(listOf(activeHabit, archivedHabit))

        reminderTimeDao.upsertAll(
            listOf(
                ReminderTimeEntity(habitId = "active", hour = 8, minute = 0, enabled = true),
                ReminderTimeEntity(habitId = "active", hour = 21, minute = 0, enabled = false),
                ReminderTimeEntity(habitId = "archived", hour = 9, minute = 0, enabled = true),
            )
        )

        val enabled = reminderTimeDao.getEnabledForActiveHabits()
        assertEquals(1, enabled.size)
        assertEquals("active", enabled.first().habitId)
        assertEquals(8, enabled.first().hour)
    }

    @Test
    fun mergeBackupData_keepsHigherValueAndDeduplicatesReminders() = runBlocking {
        val existingHabit = Habit(
            id = "h-1",
            name = "Read",
            type = HabitType.TIMED,
            colorArgb = 0xFF00897B,
            iconKey = "book",
            scheduleType = ScheduleType.DAILY,
            weekdayMask = WeekdayMask.ALL_DAYS,
            weeklyTarget = 7,
            dailyGoalMinutes = 30,
            archived = false,
            createdAtEpochDay = 20_000L,
        )
        repository.saveHabitWithReminders(
            habit = existingHabit,
            reminders = listOf(ReminderTime(habitId = "h-1", hour = 21, minute = 0, enabled = true)),
        )
        repository.upsertCompletion("h-1", 20_001L, 40, "Existing note")

        repository.mergeBackupData(
            habits = listOf(existingHabit),
            completions = listOf(
                Completion(habitId = "h-1", epochDay = 20_001L, value = 20, note = ""),
                Completion(habitId = "h-1", epochDay = 20_002L, value = 35, note = "New day"),
            ),
            reminders = listOf(
                ReminderTime(habitId = "h-1", hour = 21, minute = 0, enabled = true),
                ReminderTime(habitId = "h-1", hour = 7, minute = 30, enabled = true),
            ),
        )

        val day1 = repository.getCompletion("h-1", 20_001L)
        val day2 = repository.getCompletion("h-1", 20_002L)
        val reminders = repository.getAllRemindersOnce()

        assertEquals(40, day1?.value)
        assertEquals("Existing note", day1?.note)
        assertEquals(35, day2?.value)
        assertEquals(2, reminders.size)
    }
}
