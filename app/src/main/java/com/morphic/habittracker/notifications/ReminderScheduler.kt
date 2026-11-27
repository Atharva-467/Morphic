package com.morphic.habittracker.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for scheduling and cancelling inexact habit reminder alarms.
 */
@Singleton
class ReminderScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val timeProvider: TimeProvider,
) {
    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val mutex = Mutex()

    suspend fun reconcileAllReminders() = mutex.withLock {
        val previouslyScheduled = prefs.getStringSet(KEY_SCHEDULED_CODES, emptySet()).orEmpty()
        val settings = settingsRepository.getSettingsSnapshot()
        val activeReminders = if (settings.notificationsEnabled) {
            habitRepository.getEnabledRemindersForActiveHabits()
        } else {
            emptyList()
        }

        val activeCodes = activeReminders.map { requestCodeFor(it.id) }.toSet()

        // Cancel any obsolete request codes from deleted, disabled, or archived habits
        for (rawCode in previouslyScheduled) {
            val code = rawCode.toIntOrNull() ?: continue
            if (code !in activeCodes) {
                cancelPendingIntent(code)
            }
        }

        val now = timeProvider.localDateTime()
        val zone = timeProvider.zoneId()

        for (reminder in activeReminders) {
            val requestCode = requestCodeFor(reminder.id)
            val triggerMillis = computeNextTriggerMillis(
                now = now,
                zoneId = zone,
                hour = reminder.hour,
                minute = reminder.minute,
            )
            val pendingIntent = buildReminderPendingIntent(
                requestCode = requestCode,
                habitId = reminder.habitId,
                reminderId = reminder.id,
                isSnooze = false,
            )
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent,
            )
        }

        prefs.edit {
            putStringSet(KEY_SCHEDULED_CODES, activeCodes.map { it.toString() }.toSet())
        }
    }

    fun scheduleSnooze(
        habitId: String,
        reminderId: Long,
        delayMinutes: Int = DEFAULT_SNOOZE_MINUTES,
    ) {
        val triggerMillis = timeProvider.now()
            .plusSeconds(delayMinutes.coerceAtLeast(1) * 60L)
            .toEpochMilli()
        val requestCode = snoozeRequestCodeFor(reminderId, habitId)
        val pendingIntent = buildReminderPendingIntent(
            requestCode = requestCode,
            habitId = habitId,
            reminderId = reminderId,
            isSnooze = true,
        )
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerMillis,
            pendingIntent,
        )
    }

    private fun buildReminderPendingIntent(
        requestCode: Int,
        habitId: String,
        reminderId: Long,
        isSnooze: Boolean,
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(EXTRA_HABIT_ID, habitId)
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_IS_SNOOZE, isSnooze)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun cancelPendingIntent(requestCode: Int) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
        }
        val existing = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (existing != null) {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    companion object {
        private const val PREFS_NAME = "morphic_scheduled_reminders"
        private const val KEY_SCHEDULED_CODES = "scheduled_request_codes"
        private const val SNOOZE_OFFSET = 1_000_000
        const val DEFAULT_SNOOZE_MINUTES = 15

        const val ACTION_TRIGGER_REMINDER = "com.morphic.habittracker.ACTION_TRIGGER_REMINDER"
        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_IS_SNOOZE = "extra_is_snooze"

        fun requestCodeFor(reminderId: Long): Int =
            (reminderId and 0x0FFF_FFFFL).toInt().coerceAtLeast(1)

        fun snoozeRequestCodeFor(reminderId: Long, habitId: String): Int {
            val base = if (reminderId > 0L) reminderId.toInt() else (habitId.hashCode() and 0x0FFF_FFFF)
            return SNOOZE_OFFSET + (base and 0x0FFF_FFFF)
        }

        fun computeNextTriggerDateTime(
            now: LocalDateTime,
            hour: Int,
            minute: Int,
        ): LocalDateTime {
            val candidateToday = now.toLocalDate().atTime(hour, minute)
            return if (candidateToday.isAfter(now)) {
                candidateToday
            } else {
                candidateToday.plusDays(1)
            }
        }

        fun computeNextTriggerMillis(
            now: LocalDateTime,
            zoneId: ZoneId,
            hour: Int,
            minute: Int,
        ): Long = computeNextTriggerDateTime(now, hour, minute)
            .atZone(zoneId)
            .toInstant()
            .toEpochMilli()
    }
}
