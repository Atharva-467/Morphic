package com.morphic.habittracker.domain.model

data class ReminderTime(
    val id: Long = 0L,
    val habitId: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
) {
    init {
        require(hour in 0..23) { "hour must be in 0..23, got $hour" }
        require(minute in 0..59) { "minute must be in 0..59, got $minute" }
    }
}
