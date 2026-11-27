package com.morphic.habittracker.data.backup

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.morphic.habittracker.MainActivity
import com.morphic.habittracker.R
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.notifications.NotificationChannels
import com.morphic.habittracker.notifications.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class BackupReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationHelper: NotificationHelper,
    private val timeProvider: TimeProvider,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val settings = settingsRepository.getSettingsSnapshot()
        if (!settings.backupReminderEnabled) return Result.success()

        val habits = habitRepository.getAllHabitsOnce()
        if (habits.isEmpty()) return Result.success()

        val logicalToday = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
        val lastBackup = settings.lastBackupEpochDay
        val daysSinceBackup = if (lastBackup == null) Long.MAX_VALUE else logicalToday.toEpochDay() - lastBackup

        if (daysSinceBackup >= BACKUP_REMINDER_THRESHOLD_DAYS && notificationHelper.canPostNotifications()) {
            postBackupReminderNotification()
        }

        return Result.success()
    }

    private fun postBackupReminderNotification() {
        val openAppIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            BACKUP_NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(
            applicationContext,
            NotificationChannels.WEEKLY_SUMMARY_CHANNEL_ID,
        )
            .setSmallIcon(R.drawable.ic_notification_morphic)
            .setContentTitle("Back up your Morphic habits")
            .setContentText("Export a local JSON backup in Settings to keep your streaks safe.")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(BACKUP_NOTIFICATION_ID, notification)
    }

    companion object {
        private const val WORK_NAME = "morphic_backup_reminder_check"
        private const val BACKUP_REMINDER_THRESHOLD_DAYS = 30L
        private const val BACKUP_NOTIFICATION_ID = 900_002

        fun schedulePeriodicCheck(context: Context) {
            val request = PeriodicWorkRequestBuilder<BackupReminderWorker>(7, TimeUnit.DAYS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
