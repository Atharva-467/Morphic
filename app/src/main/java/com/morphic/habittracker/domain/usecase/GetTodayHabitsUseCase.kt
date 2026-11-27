package com.morphic.habittracker.domain.usecase

import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.StreakInfo
import com.morphic.habittracker.domain.model.UserSettings
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class TodayHabitItem(
    val habit: Habit,
    val todayCompletion: Completion?,
    val streakInfo: StreakInfo,
    val isMetToday: Boolean,
)

data class TodayHabitsSnapshot(
    val logicalToday: LocalDate,
    val isInRolloverWindow: Boolean,
    val dueTodayItems: List<TodayHabitItem>,
    val weeklyTargetItems: List<TodayHabitItem>,
    val completedDueCount: Int,
    val totalDueCount: Int,
    val totalStudyMinutesToday: Int,
)

/**
 * Pure Kotlin use case partitioning active habits for logical today and computing live streaks.
 */
class GetTodayHabitsUseCase @Inject constructor(
    private val computeStreakUseCase: ComputeStreakUseCase,
) {

    operator fun invoke(
        habits: List<Habit>,
        completions: List<Completion>,
        clock: Clock,
        settings: UserSettings,
    ): TodayHabitsSnapshot {
        val logicalToday = LogicalDateCalculator.today(clock, settings.dayRolloverHour)
        val todayEpoch = logicalToday.toEpochDay()
        val inRollover = LogicalDateCalculator.isInRolloverWindow(clock, settings.dayRolloverHour)

        val completionsByHabit = completions.groupBy { it.habitId }
        val activeHabits = habits.filter { !it.archived }

        val dueTodayItems = mutableListOf<TodayHabitItem>()
        val weeklyTargetItems = mutableListOf<TodayHabitItem>()
        var totalStudyMinutesToday = 0

        for (habit in activeHabits) {
            val habitCompletions = completionsByHabit[habit.id].orEmpty()
            val todayCompletion = habitCompletions.firstOrNull { it.epochDay == todayEpoch }
            if (habit.type == HabitType.TIMED && todayCompletion != null) {
                totalStudyMinutesToday += todayCompletion.value.coerceAtLeast(0)
            }

            val streakInfo = computeStreakUseCase(
                habit = habit,
                completions = habitCompletions,
                today = logicalToday,
                weekStartDay = settings.weekStartDay,
            )

            val item = TodayHabitItem(
                habit = habit,
                todayCompletion = todayCompletion,
                streakInfo = streakInfo,
                isMetToday = streakInfo.isMetToday,
            )

            when (habit.scheduleType) {
                ScheduleType.WEEKLY_TARGET -> weeklyTargetItems.add(item)
                ScheduleType.DAILY,
                ScheduleType.WEEKDAYS -> {
                    if (habit.isScheduledOn(logicalToday.dayOfWeek)) {
                        dueTodayItems.add(item)
                    }
                }
            }
        }

        val completedDueCount = dueTodayItems.count { it.isMetToday }

        return TodayHabitsSnapshot(
            logicalToday = logicalToday,
            isInRolloverWindow = inRollover,
            dueTodayItems = dueTodayItems,
            weeklyTargetItems = weeklyTargetItems,
            completedDueCount = completedDueCount,
            totalDueCount = dueTodayItems.size,
            totalStudyMinutesToday = totalStudyMinutesToday,
        )
    }
}
