package com.morphic.habittracker.ui.screens.today

import app.cash.turbine.test
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ReminderTime
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.domain.model.UserSettings
import com.morphic.habittracker.domain.model.WeekdayMask
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.domain.usecase.ComputeStreakUseCase
import com.morphic.habittracker.domain.usecase.GetTodayHabitsUseCase
import com.morphic.habittracker.domain.usecase.LogTimedStudyUseCase
import com.morphic.habittracker.domain.usecase.ToggleCompletionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val zone = ZoneId.of("UTC")
    private val fixedClock = Clock.fixed(
        LocalDateTime.of(2026, 11, 28, 9, 0).atZone(zone).toInstant(),
        zone,
    )
    private val timeProvider = object : TimeProvider {
        override val clock: Clock = fixedClock
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `toggling check habit and logging timed habit updates uiState reactively`() = runTest(testDispatcher) {
        val habitRepo = FakeHabitRepository()
        val settingsRepo = FakeSettingsRepository()
        val checkHabit = Habit(
            id = "h-check",
            name = "Read",
            type = HabitType.CHECK,
            colorArgb = 0xFF00897B,
            iconKey = "book",
            scheduleType = ScheduleType.DAILY,
            weekdayMask = WeekdayMask.ALL_DAYS,
            weeklyTarget = 7,
            dailyGoalMinutes = 1,
            archived = false,
            createdAtEpochDay = LocalDate.of(2026, 11, 20).toEpochDay(),
        )
        val timedHabit = Habit(
            id = "h-timed",
            name = "DSA",
            type = HabitType.TIMED,
            colorArgb = 0xFF4A5BD6,
            iconKey = "code",
            scheduleType = ScheduleType.DAILY,
            weekdayMask = WeekdayMask.ALL_DAYS,
            weeklyTarget = 7,
            dailyGoalMinutes = 45,
            archived = false,
            createdAtEpochDay = LocalDate.of(2026, 11, 20).toEpochDay(),
        )
        habitRepo.upsertHabit(checkHabit)
        habitRepo.upsertHabit(timedHabit)

        val viewModel = TodayViewModel(
            habitRepository = habitRepo,
            settingsRepository = settingsRepo,
            getTodayHabitsUseCase = GetTodayHabitsUseCase(ComputeStreakUseCase()),
            toggleCompletionUseCase = ToggleCompletionUseCase(habitRepo, settingsRepo, timeProvider),
            logTimedStudyUseCase = LogTimedStudyUseCase(habitRepo, settingsRepo, timeProvider),
            timeProvider = timeProvider,
        )

        viewModel.uiState.test {
            skipItems(1) // initial loading state
            val loaded = awaitItem()
            assertEquals(2, loaded.dueTodayItems.size)
            assertEquals(0, loaded.completedDueCount)

            viewModel.onEvent(TodayUiEvent.ToggleHabit("h-check"))
            advanceUntilIdle()
            val afterCheck = awaitItem()
            assertEquals(1, afterCheck.completedDueCount)
            assertEquals(1, afterCheck.completedTodayItems.size)

            viewModel.onEvent(TodayUiEvent.SaveQuickLog("h-timed", 45, "Graphs"))
            advanceUntilIdle()
            val afterTimed = awaitItem()
            assertEquals(2, afterTimed.completedDueCount)
            assertEquals(45, afterTimed.totalStudyMinutesToday)
            assertTrue(afterTimed.dueTodayItems.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private class FakeHabitRepository : HabitRepository {
        private val habits = MutableStateFlow<List<Habit>>(emptyList())
        private val completions = MutableStateFlow<List<Completion>>(emptyList())
        private val reminders = MutableStateFlow<List<ReminderTime>>(emptyList())

        override fun observeActiveHabits(): Flow<List<Habit>> = habits.map { list -> list.filter { !it.archived } }
        override fun observeAllHabits(): Flow<List<Habit>> = habits
        override fun observeHabitById(habitId: String): Flow<Habit?> = habits.map { list -> list.firstOrNull { it.id == habitId } }
        override suspend fun getHabitById(habitId: String): Habit? = habits.value.firstOrNull { it.id == habitId }
        override suspend fun getAllHabitsOnce(): List<Habit> = habits.value
        override suspend fun upsertHabit(habit: Habit) {
            habits.value = habits.value.filterNot { it.id == habit.id } + habit
        }
        override suspend fun saveHabitWithReminders(habit: Habit, reminders: List<ReminderTime>) {
            upsertHabit(habit)
            this.reminders.value = this.reminders.value.filterNot { it.habitId == habit.id } + reminders
        }
        override suspend fun setHabitArchived(habitId: String, archived: Boolean) {
            habits.value = habits.value.map { if (it.id == habitId) it.copy(archived = archived) else it }
        }
        override suspend fun deleteHabit(habitId: String) {
            habits.value = habits.value.filterNot { it.id == habitId }
            completions.value = completions.value.filterNot { it.habitId == habitId }
        }
        override fun observeCompletionsForHabit(habitId: String): Flow<List<Completion>> =
            completions.map { list -> list.filter { it.habitId == habitId } }
        override fun observeCompletionsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<Completion>> =
            completions.map { list -> list.filter { it.epochDay in startEpochDay..endEpochDay } }
        override fun observeAllCompletions(): Flow<List<Completion>> = completions
        override suspend fun getAllCompletionsOnce(): List<Completion> = completions.value
        override suspend fun getCompletion(habitId: String, epochDay: Long): Completion? =
            completions.value.firstOrNull { it.habitId == habitId && it.epochDay == epochDay }
        override suspend fun upsertCompletion(habitId: String, epochDay: Long, value: Int, note: String?) {
            completions.value = completions.value.filterNot { it.habitId == habitId && it.epochDay == epochDay } +
                Completion(habitId = habitId, epochDay = epochDay, value = value, note = note)
        }
        override suspend fun deleteCompletion(habitId: String, epochDay: Long) {
            completions.value = completions.value.filterNot { it.habitId == habitId && it.epochDay == epochDay }
        }
        override fun observeRemindersForHabit(habitId: String): Flow<List<ReminderTime>> =
            reminders.map { list -> list.filter { it.habitId == habitId } }
        override suspend fun getAllRemindersOnce(): List<ReminderTime> = reminders.value
        override suspend fun getEnabledRemindersForActiveHabits(): List<ReminderTime> = reminders.value.filter { it.enabled }
        override suspend fun upsertReminder(reminder: ReminderTime): Long = reminder.id
        override suspend fun setReminderEnabled(reminderId: Long, enabled: Boolean) = Unit
        override suspend fun deleteReminder(reminderId: Long) = Unit
        override suspend fun replaceAllData(habits: List<Habit>, completions: List<Completion>, reminders: List<ReminderTime>) = Unit
        override suspend fun mergeBackupData(habits: List<Habit>, completions: List<Completion>, reminders: List<ReminderTime>) = Unit
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val state = MutableStateFlow(UserSettings())
        override val settings: Flow<UserSettings> = state
        override suspend fun getSettingsSnapshot(): UserSettings = state.value
        override suspend fun setThemeMode(themeMode: ThemeMode) { state.value = state.value.copy(themeMode = themeMode) }
        override suspend fun setUseDynamicColor(enabled: Boolean) { state.value = state.value.copy(useDynamicColor = enabled) }
        override suspend fun setWeekStartDay(dayOfWeek: DayOfWeek) { state.value = state.value.copy(weekStartDay = dayOfWeek) }
        override suspend fun setDayRolloverHour(hour: Int) { state.value = state.value.copy(dayRolloverHour = hour) }
        override suspend fun setNotificationsEnabled(enabled: Boolean) { state.value = state.value.copy(notificationsEnabled = enabled) }
        override suspend fun setBackupReminderEnabled(enabled: Boolean) { state.value = state.value.copy(backupReminderEnabled = enabled) }
        override suspend fun setLastBackupEpochDay(epochDay: Long?) { state.value = state.value.copy(lastBackupEpochDay = epochDay) }
        override suspend fun updateSettings(settings: UserSettings) { state.value = settings }
    }
}
