package com.morphic.habittracker.domain.model

import java.time.LocalDate

data class DailyStudyPoint(
    val date: LocalDate,
    val minutes: Int,
)

data class WeeklyTrendPoint(
    val weekStartDate: LocalDate,
    val completionRate: Float,
    val metCount: Int,
    val scheduledCount: Int,
)

data class HabitDetailStats(
    val habitId: String,
    val streakInfo: StreakInfo,
    val totalMetDays: Int,
    val totalStudyMinutes: Long,
    val completionRate: Float,
    val heatmapLevelsByDate: Map<LocalDate, Int>,
)

data class HabitStats(
    val filterHabitId: String?,
    val weeklyCompletionRate: Float,
    val monthlyCompletionRate: Float,
    val totalStudyMinutesThisWeek: Long,
    val totalStudyMinutesAllTime: Long,
    val bestActiveStreak: Int,
    val dailyStudyMinutes: List<DailyStudyPoint>,
    val weeklyCompletionTrend: List<WeeklyTrendPoint>,
    val heatmapLevelsByDate: Map<LocalDate, Int>,
)
