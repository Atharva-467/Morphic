package com.morphic.habittracker.domain.model

enum class StreakUnit {
    DAYS,
    WEEKS,
}

data class StreakPolicy(
    val graceScheduledDays: Int = 0,
) {
    init {
        require(graceScheduledDays >= 0) { "graceScheduledDays must be >= 0" }
    }
}

data class StreakInfo(
    val currentStreak: Int,
    val longestStreak: Int,
    val unit: StreakUnit,
    val isMetToday: Boolean,
    val isCurrentPeriodMet: Boolean,
    val currentPeriodCompletedCount: Int,
    val currentPeriodTargetCount: Int,
)
