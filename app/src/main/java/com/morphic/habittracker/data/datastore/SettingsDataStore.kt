package com.morphic.habittracker.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.DayOfWeek
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val WEEK_START_DAY = stringPreferencesKey("week_start_day")
        val DAY_ROLLOVER_HOUR = intPreferencesKey("day_rollover_hour")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BACKUP_REMINDER_ENABLED = booleanPreferencesKey("backup_reminder_enabled")
        val LAST_BACKUP_EPOCH_DAY = longPreferencesKey("last_backup_epoch_day")
    }

    val settingsFlow: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs.toUserSettings() }

    suspend fun getSnapshot(): UserSettings = settingsFlow.first()

    suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setWeekStartDay(dayOfWeek: DayOfWeek) {
        dataStore.edit { prefs ->
            prefs[Keys.WEEK_START_DAY] = dayOfWeek.name
        }
    }

    suspend fun setDayRolloverHour(hour: Int) {
        val clamped = hour.coerceIn(
            LogicalDateCalculator.MIN_ROLLOVER_HOUR,
            LogicalDateCalculator.MAX_ROLLOVER_HOUR,
        )
        dataStore.edit { prefs ->
            prefs[Keys.DAY_ROLLOVER_HOUR] = clamped
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setBackupReminderEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.BACKUP_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setLastBackupEpochDay(epochDay: Long?) {
        dataStore.edit { prefs ->
            if (epochDay == null) {
                prefs.remove(Keys.LAST_BACKUP_EPOCH_DAY)
            } else {
                prefs[Keys.LAST_BACKUP_EPOCH_DAY] = epochDay
            }
        }
    }

    suspend fun updateSettings(settings: UserSettings) {
        val clampedRollover = settings.dayRolloverHour.coerceIn(
            LogicalDateCalculator.MIN_ROLLOVER_HOUR,
            LogicalDateCalculator.MAX_ROLLOVER_HOUR,
        )
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = settings.themeMode.name
            prefs[Keys.USE_DYNAMIC_COLOR] = settings.useDynamicColor
            prefs[Keys.WEEK_START_DAY] = settings.weekStartDay.name
            prefs[Keys.DAY_ROLLOVER_HOUR] = clampedRollover
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[Keys.BACKUP_REMINDER_ENABLED] = settings.backupReminderEnabled
            if (settings.lastBackupEpochDay == null) {
                prefs.remove(Keys.LAST_BACKUP_EPOCH_DAY)
            } else {
                prefs[Keys.LAST_BACKUP_EPOCH_DAY] = settings.lastBackupEpochDay
            }
        }
    }

    private fun Preferences.toUserSettings(): UserSettings {
        val themeMode = this[Keys.THEME_MODE]
            ?.let { raw -> ThemeMode.entries.firstOrNull { it.name == raw } }
            ?: ThemeMode.SYSTEM

        val weekStartDay = this[Keys.WEEK_START_DAY]
            ?.let { raw -> DayOfWeek.entries.firstOrNull { it.name == raw } }
            ?: DayOfWeek.MONDAY

        val rolloverHour = (this[Keys.DAY_ROLLOVER_HOUR] ?: 0).coerceIn(
            LogicalDateCalculator.MIN_ROLLOVER_HOUR,
            LogicalDateCalculator.MAX_ROLLOVER_HOUR,
        )

        return UserSettings(
            themeMode = themeMode,
            useDynamicColor = this[Keys.USE_DYNAMIC_COLOR] ?: true,
            weekStartDay = weekStartDay,
            dayRolloverHour = rolloverHour,
            notificationsEnabled = this[Keys.NOTIFICATIONS_ENABLED] ?: false,
            backupReminderEnabled = this[Keys.BACKUP_REMINDER_ENABLED] ?: true,
            lastBackupEpochDay = this[Keys.LAST_BACKUP_EPOCH_DAY],
        )
    }

    companion object {
        const val DATASTORE_FILE_NAME: String = "morphic_settings.preferences_pb"
    }
}
