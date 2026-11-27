package com.morphic.habittracker.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object NotificationChannels {
    const val HABIT_REMINDERS_CHANNEL_ID = "habit_reminders"
    const val WEEKLY_SUMMARY_CHANNEL_ID = "weekly_summary"
    const val STUDY_TIMER_CHANNEL_ID = "study_timer"

    fun createAll(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val remindersChannel = NotificationChannel(
            HABIT_REMINDERS_CHANNEL_ID,
            "Habit reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Scheduled reminders for your daily and weekly habits."
        }

        val summaryChannel = NotificationChannel(
            WEEKLY_SUMMARY_CHANNEL_ID,
            "Weekly summary",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Weekly consistency and backup check-in notifications."
        }

        val timerChannel = NotificationChannel(
            STUDY_TIMER_CHANNEL_ID,
            "Study timer",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Ongoing focus timer progress while studying."
            setShowBadge(false)
        }

        manager.createNotificationChannels(listOf(remindersChannel, summaryChannel, timerChannel))
    }
}
