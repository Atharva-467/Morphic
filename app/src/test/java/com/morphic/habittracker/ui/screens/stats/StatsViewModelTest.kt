package com.morphic.habittracker.ui.screens.stats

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
import com.morphic.habittracker.domain.usecase.BuildStatsUseCase
import com.morphic.habittracker.domain.usecase.ComputeStreakUseCase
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
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val zone = ZoneId.of("UTC")
    private val timeProvider = object : TimeProvider {
        override val clock: Clock = Clock.fixed(
            LocalDateTime.of(2026, 11, 28, 12, 0).atZone(zone).toInstant(),
            zone,
        )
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
    fun `filtering by habit and switching bar chart range updates StatsUiState`() = runTest(testDispatcher) {
        val timed = Habit(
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
        val check = Habit(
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
        val completions = listOf(
            Completion(habitId = "h-timed", epochDay = LocalDate.of(2026, 11, 28).toEpochDay(), value = 60),
            Completion(habitId = "h-check", epochDay = LocalDate.of(2026, 11, 28).toEpochDay(), value = 1),
        )

        val viewModel = StatsViewModel(
            habitRepository = FakeHabitRepo(listOf(timed, check), completions),
            settingsRepository = FakeSettingsRepo(),
            buildStatsUseCase = BuildStatsUseCase(ComputeStreakUseCase()),
            timeProvider = timeProvider,
        )

        viewModel.uiState.test {
            skipItems(1) // initial loading
            val allState = awaitItem()
            assertEquals(3, allState.filterChips.size)
            assertEquals(7, allState.dailyStudyBars.size)
            assertEquals("1h", allState.totalStudyWeekFormatted)

            viewModel.onEvent(StatsUiEvent.StudyRangeSelected(StudyRangeOption.THIRTY_DAYS))
            advanceUntilIdle()
            val thirtyDays = awaitItem()
            assertEquals(30, thirtyDays.dailyStudyBars.size)

            viewModel.onEvent(StatsUiEvent.FilterSelected("h-check"))
            advanceUntilIdle()
            val checkOnly = awaitItem()
            assertEquals("h-check", checkOnly.selectedHabitId)
            assertEquals("0m", checkOnly.totalStudyWeekFormatted)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private class FakeHabitRepo(
        initialHabits: List<Habit>,
        initialCompletions: List<Completion>,
    ) : HabitRepository {
        private val habits = MutableStateFlow(initialHabits)
        private val completions = MutableStateFlow(initialCompletions)
        override fun observeActiveHabits(): Flow<List<Habit>> = habits.map { l -> l.filter { !it.archived } }
        override fun observeAllHabits(): Flow<List<Habit>> = habits
        override fun observeHabitById(habitId: String): Flow<Habit?> = habits.map { l -> l.firstOrNull { it.id == habitId } }
        override suspend fun getHabitById(habitId: String): Habit? = habits.value.firstOrNull { it.id == habitId }
        override suspend fun getAllHabitsOnce(): List<Habit> = habits.value
        override suspend fun upsertHabit(habit: Habit) = Unit
        override suspend fun saveHabitWithReminders(habit: Habit, reminders: List<ReminderTime>) = Unit
        override suspend fun setHabitArchived(habitId: String, archived: Boolean) = Unit
        override suspend fun deleteHabit(habitId: String) = Unit
        override fun observeCompletionsForHabit(habitId: String): Flow<List<Completion>> = completions
        override fun observeCompletionsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<Completion>> = completions
        override fun observeAllCompletions(): Flow<List<Completion>> = completions
        override suspend fun getAllCompletionsOnce(): List<Completion> = completions.value
        override suspend fun getCompletion(habitId: String, epochDay: Long): Completion? = null
        override suspend fun upsertCompletion(habitId: String, epochDay: Long, value: Int, note: String?) = Unit
        override suspend fun deleteCompletion(habitId: String, epochDay: Long) = Unit
        override fun observeRemindersForHabit(habitId: String): Flow<List<ReminderTime>> = MutableStateFlow(emptyList())
        override suspend fun getAllRemindersOnce(): List<ReminderTime> = emptyList()
        override suspend fun getEnabledRemindersForActiveHabits(): List<ReminderTime> = emptyList()
        override suspend fun upsertReminder(reminder: ReminderTime): Long = 0L
        override suspend fun setReminderEnabled(reminderId: Long, enabled: Boolean) = Unit
        override suspend fun deleteReminder(reminderId: Long) = Unit
        override suspend fun replaceAllData(habits: List<Habit>, completions: List<Completion>, reminders: List<ReminderTime>) = Unit
        override suspend fun mergeBackupData(habits: List<Habit>, completions: List<Completion>, reminders: List<ReminderTime>) = Unit
    }

    private class FakeSettingsRepo : SettingsRepository {
        private val state = MutableStateFlow(UserSettings())
        override val settings: Flow<UserSettings> = state
        override suspend fun getSettingsSnapshot(): UserSettings = state.value
        override suspend fun setThemeMode(themeMode: ThemeMode) = Unit
        override suspend fun setUseDynamicColor(enabled: Boolean) = Unit
        override suspend fun setWeekStartDay(dayOfWeek: DayOfWeek) = Unit
        override suspend fun setDayRolloverHour(hour: Int) = Unit
        override suspend fun setNotificationsEnabled(enabled: Boolean) = Unit
        override suspend fun setBackupReminderEnabled(enabled: Boolean) = Unit
        override suspend fun setLastBackupEpochDay(epochDay: Long?) = Unit
        override suspend fun updateSettings(settings: UserSettings) = Unit
    }
}
