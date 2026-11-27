package com.morphic.habittracker.domain.model

data class Completion(
    val id: Long = 0L,
    val habitId: String,
    val epochDay: Long,
    val value: Int,
    val note: String? = null,
)
