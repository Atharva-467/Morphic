package com.morphic.habittracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.morphic.habittracker.core.di.IoDispatcher
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReminderActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var habitRepository: HabitRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var timeProvider: TimeProvider

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    @IoDispatcher
    lateinit var ioDispatcher: CoroutineDispatcher

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        val notificationId = intent.getIntExtra(
            EXTRA_NOTIFICATION_ID,
            NotificationHelper.notificationIdFor(habitId),
        )

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + ioDispatcher).launch {
            try {
                when (intent.action) {
                    ACTION_MARK_DONE -> {
                        val habit = habitRepository.getHabitById(habitId)
                        if (habit != null) {
                            val settings = settingsRepository.getSettingsSnapshot()
                            val logicalToday = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
                            val epochDay = logicalToday.toEpochDay()
                            val existing = habitRepository.getCompletion(habitId, epochDay)
                            val targetValue = when (habit.type) {
                                HabitType.CHECK -> 1
                                HabitType.TIMED -> maxOf(existing?.value ?: 0, habit.dailyGoalMinutes)
                            }
                            habitRepository.upsertCompletion(
                                habitId = habitId,
                                epochDay = epochDay,
                                value = targetValue,
                                note = existing?.note,
                            )
                        }
                        notificationHelper.cancelNotification(notificationId)
                        reminderScheduler.reconcileAllReminders()
                    }
                    ACTION_SNOOZE -> {
                        reminderScheduler.scheduleSnooze(
                            habitId = habitId,
                            reminderId = reminderId,
                            delayMinutes = ReminderScheduler.DEFAULT_SNOOZE_MINUTES,
                        )
                        notificationHelper.cancelNotification(notificationId)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_DONE = "com.morphic.habittracker.ACTION_MARK_DONE"
        const val ACTION_SNOOZE = "com.morphic.habittracker.ACTION_SNOOZE"
        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
