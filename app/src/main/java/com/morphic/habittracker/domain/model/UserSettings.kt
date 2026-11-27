package com.morphic.habittracker.domain.model

import java.time.DayOfWeek

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val weekStartDay: DayOfWeek = DayOfWeek.MONDAY,
    val dayRolloverHour: Int = 0,
    val notificationsEnabled: Boolean = false,
    val backupReminderEnabled: Boolean = true,
    val lastBackupEpochDay: Long? = null,
)
