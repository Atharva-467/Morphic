package com.morphic.habittracker.data.repo

import com.morphic.habittracker.data.datastore.SettingsDataStore
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.domain.model.UserSettings
import com.morphic.habittracker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
) : SettingsRepository {

    override val settings: Flow<UserSettings> = settingsDataStore.settingsFlow

    override suspend fun getSettingsSnapshot(): UserSettings = settingsDataStore.getSnapshot()

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        settingsDataStore.setThemeMode(themeMode)
    }

    override suspend fun setUseDynamicColor(enabled: Boolean) {
        settingsDataStore.setUseDynamicColor(enabled)
    }

    override suspend fun setWeekStartDay(dayOfWeek: DayOfWeek) {
        settingsDataStore.setWeekStartDay(dayOfWeek)
    }

    override suspend fun setDayRolloverHour(hour: Int) {
        settingsDataStore.setDayRolloverHour(hour)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        settingsDataStore.setNotificationsEnabled(enabled)
    }

    override suspend fun setBackupReminderEnabled(enabled: Boolean) {
        settingsDataStore.setBackupReminderEnabled(enabled)
    }

    override suspend fun setLastBackupEpochDay(epochDay: Long?) {
        settingsDataStore.setLastBackupEpochDay(epochDay)
    }

    override suspend fun updateSettings(settings: UserSettings) {
        settingsDataStore.updateSettings(settings)
    }
}
