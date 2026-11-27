package com.morphic.habittracker.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object TodayRoute

@Serializable
data object StatsRoute

@Serializable
data object SettingsRoute

@Serializable
data class HabitDetailRoute(val habitId: String)

@Serializable
data class HabitEditorRoute(val habitId: String? = null)

@Serializable
data class StudyTimerRoute(val habitId: String)
