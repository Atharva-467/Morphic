package com.morphic.habittracker.domain.repository

import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek

interface SettingsRepository {

    val settings: Flow<UserSettings>

    suspend fun getSettingsSnapshot(): UserSettings

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setUseDynamicColor(enabled: Boolean)

    suspend fun setWeekStartDay(dayOfWeek: DayOfWeek)

    suspend fun setDayRolloverHour(hour: Int)

    suspend fun setNotificationsEnabled(enabled: Boolean)

    suspend fun setBackupReminderEnabled(enabled: Boolean)

    suspend fun setLastBackupEpochDay(epochDay: Long?)

    suspend fun updateSettings(settings: UserSettings)
}
