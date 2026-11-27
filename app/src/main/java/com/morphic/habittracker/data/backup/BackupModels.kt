package com.morphic.habittracker.data.backup

import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ReminderTime
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.domain.model.UserSettings
import com.morphic.habittracker.ui.components.BackupSummary
import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable
data class BackupEnvelope(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtIso: String,
    val appVersionName: String,
    val payload: BackupPayload,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION: Int = 1
    }
}

@Serializable
data class BackupPayload(
    val habits: List<BackupHabit> = emptyList(),
    val completions: List<BackupCompletion> = emptyList(),
    val reminders: List<BackupReminder> = emptyList(),
    val settings: BackupSettings = BackupSettings(),
)

@Serializable
data class BackupHabit(
    val id: String,
    val name: String,
    val type: String,
    val colorArgb: Long,
    val iconKey: String,
    val scheduleType: String,
    val weekdayMask: Int,
    val weeklyTarget: Int,
    val dailyGoalMinutes: Int,
    val archived: Boolean,
    val createdAtEpochDay: Long,
)

@Serializable
data class BackupCompletion(
    val habitId: String,
    val epochDay: Long,
    val value: Int,
    val note: String? = null,
)

@Serializable
data class BackupReminder(
    val habitId: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
)

@Serializable
data class BackupSettings(
    val themeMode: String = ThemeMode.SYSTEM.name,
    val useDynamicColor: Boolean = true,
    val weekStartDay: String = DayOfWeek.MONDAY.name,
    val dayRolloverHour: Int = 0,
    val notificationsEnabled: Boolean = false,
    val backupReminderEnabled: Boolean = true,
    val lastBackupEpochDay: Long? = null,
)

data class ParsedBackup(
    val envelope: BackupEnvelope,
    val summary: BackupSummary,
)

fun Habit.toBackupHabit(): BackupHabit = BackupHabit(
    id = id,
    name = name,
    type = type.name,
    colorArgb = colorArgb,
    iconKey = iconKey,
    scheduleType = scheduleType.name,
    weekdayMask = weekdayMask,
    weeklyTarget = weeklyTarget,
    dailyGoalMinutes = dailyGoalMinutes,
    archived = archived,
    createdAtEpochDay = createdAtEpochDay,
)

fun BackupHabit.toDomain(): Habit {
    val parsedType = HabitType.entries.firstOrNull { it.name == type }
        ?: throw BackupException("Unknown habit type '$type' for habit '$name'")
    val parsedSchedule = ScheduleType.entries.firstOrNull { it.name == scheduleType }
        ?: throw BackupException("Unknown schedule type '$scheduleType' for habit '$name'")
    if (id.isBlank()) throw BackupException("Habit id cannot be blank")
    if (name.isBlank()) throw BackupException("Habit name cannot be blank")
    if (dailyGoalMinutes <= 0) throw BackupException("Invalid dailyGoalMinutes for '$name'")
    if (weeklyTarget !in 1..7) throw BackupException("Invalid weeklyTarget for '$name'")

    return Habit(
        id = id,
        name = name,
        type = parsedType,
        colorArgb = colorArgb,
        iconKey = iconKey,
        scheduleType = parsedSchedule,
        weekdayMask = weekdayMask,
        weeklyTarget = weeklyTarget,
        dailyGoalMinutes = dailyGoalMinutes,
        archived = archived,
        createdAtEpochDay = createdAtEpochDay,
    )
}

fun Completion.toBackupCompletion(): BackupCompletion = BackupCompletion(
    habitId = habitId,
    epochDay = epochDay,
    value = value,
    note = note,
)

fun BackupCompletion.toDomain(): Completion {
    if (habitId.isBlank()) throw BackupException("Completion habitId cannot be blank")
    if (value < 0) throw BackupException("Completion value cannot be negative")
    return Completion(
        id = 0L,
        habitId = habitId,
        epochDay = epochDay,
        value = value,
        note = note,
    )
}

fun ReminderTime.toBackupReminder(): BackupReminder = BackupReminder(
    habitId = habitId,
    hour = hour,
    minute = minute,
    enabled = enabled,
)

fun BackupReminder.toDomain(): ReminderTime {
    if (habitId.isBlank()) throw BackupException("Reminder habitId cannot be blank")
    if (hour !in 0..23 || minute !in 0..59) {
        throw BackupException("Invalid reminder time $hour:$minute")
    }
    return ReminderTime(
        id = 0L,
        habitId = habitId,
        hour = hour,
        minute = minute,
        enabled = enabled,
    )
}

fun UserSettings.toBackupSettings(): BackupSettings = BackupSettings(
    themeMode = themeMode.name,
    useDynamicColor = useDynamicColor,
    weekStartDay = weekStartDay.name,
    dayRolloverHour = dayRolloverHour,
    notificationsEnabled = notificationsEnabled,
    backupReminderEnabled = backupReminderEnabled,
    lastBackupEpochDay = lastBackupEpochDay,
)

fun BackupSettings.toDomain(): UserSettings = UserSettings(
    themeMode = ThemeMode.entries.firstOrNull { it.name == themeMode } ?: ThemeMode.SYSTEM,
    useDynamicColor = useDynamicColor,
    weekStartDay = DayOfWeek.entries.firstOrNull { it.name == weekStartDay } ?: DayOfWeek.MONDAY,
    dayRolloverHour = dayRolloverHour.coerceIn(
        LogicalDateCalculator.MIN_ROLLOVER_HOUR,
        LogicalDateCalculator.MAX_ROLLOVER_HOUR,
    ),
    notificationsEnabled = notificationsEnabled,
    backupReminderEnabled = backupReminderEnabled,
    lastBackupEpochDay = lastBackupEpochDay,
)

fun BackupEnvelope.toSummary(zoneId: ZoneId): BackupSummary {
    val displayDate = runCatching {
        val instant = Instant.parse(exportedAtIso)
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
            .withZone(zoneId)
            .format(instant)
    }.getOrElse { exportedAtIso.take(10) }

    return BackupSummary(
        habitCount = payload.habits.size,
        completionCount = payload.completions.size,
        reminderCount = payload.reminders.size,
        exportedAtDisplay = displayDate,
        schemaVersion = schemaVersion,
    )
}

open class BackupException(message: String, cause: Throwable? = null) : Exception(message, cause)

class UnsupportedBackupVersionException(
    val foundVersion: Int,
    val maxSupportedVersion: Int,
) : BackupException(
    "Backup schema v$foundVersion is not supported (max supported: v$maxSupportedVersion). Please update Morphic."
)
