package com.morphic.habittracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.morphic.habittracker.core.di.IoDispatcher
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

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
        val habitId = intent.getStringExtra(ReminderScheduler.EXTRA_HABIT_ID) ?: return
        val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        val isSnooze = intent.getBooleanExtra(ReminderScheduler.EXTRA_IS_SNOOZE, false)

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + ioDispatcher).launch {
            try {
                val settings = settingsRepository.getSettingsSnapshot()
                val habit = habitRepository.getHabitById(habitId)

                if (settings.notificationsEnabled && habit != null && !habit.archived) {
                    val logicalToday = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
                    val isScheduledToday = when (habit.scheduleType) {
                        ScheduleType.DAILY -> true
                        ScheduleType.WEEKDAYS -> habit.isScheduledOn(logicalToday.dayOfWeek)
                        ScheduleType.WEEKLY_TARGET -> true
                    }
                    val existingCompletion = habitRepository.getCompletion(
                        habitId = habit.id,
                        epochDay = logicalToday.toEpochDay(),
                    )
                    val alreadyMetToday = existingCompletion != null && habit.isMetByValue(existingCompletion.value)

                    if (isScheduledToday && !alreadyMetToday) {
                        notificationHelper.showHabitReminder(habit, reminderId)
                    }
                }

                if (!isSnooze) {
                    reminderScheduler.reconcileAllReminders()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
