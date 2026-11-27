package com.morphic.habittracker.timer

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.morphic.habittracker.MainActivity
import com.morphic.habittracker.R
import com.morphic.habittracker.core.di.IoDispatcher
import com.morphic.habittracker.domain.usecase.LogTimedStudyUseCase
import com.morphic.habittracker.notifications.NotificationChannels
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class StudyTimerService : Service() {

    @Inject
    lateinit var timerManager: StudyTimerManager

    @Inject
    lateinit var logTimedStudyUseCase: LogTimedStudyUseCase

    @Inject
    @IoDispatcher
    lateinit var ioDispatcher: CoroutineDispatcher

    private val serviceScope = CoroutineScope(SupervisorJob())
    private var tickerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_OR_RESUME -> {
                timerManager.startOrResume()
                promoteToForeground()
                startTicker()
            }
            ACTION_PAUSE -> {
                timerManager.pause()
                tickerJob?.cancel()
                updateOngoingNotification()
            }
            ACTION_FINISH_AND_LOG -> {
                finishAndLogSession()
            }
            ACTION_STOP_DISCARD -> {
                tickerJob?.cancel()
                timerManager.clearSession()
                stopForegroundAndSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun promoteToForeground() {
        val notification = buildNotification(timerManager.state.value)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = serviceScope.launch {
            while (isActive && timerManager.state.value.isRunning) {
                timerManager.tick()
                updateOngoingNotification()
                delay(500L)
            }
        }
    }

    private fun finishAndLogSession() {
        tickerJob?.cancel()
        timerManager.tick()
        timerManager.pause()
        val snapshot = timerManager.state.value
        val habitId = snapshot.habitId
        val minutes = snapshot.roundedMinutesToLog()

        serviceScope.launch(ioDispatcher) {
            try {
                if (habitId != null && minutes > 0) {
                    logTimedStudyUseCase.addMinutes(
                        habitId = habitId,
                        minutesToAdd = minutes,
                    )
                }
            } finally {
                timerManager.clearSession()
                stopForegroundAndSelf()
            }
        }
    }

    private fun stopForegroundAndSelf() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updateOngoingNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(timerManager.state.value))
    }

    private fun buildNotification(state: StudyTimerSessionState): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            10,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val toggleActionIntent = Intent(this, StudyTimerService::class.java).apply {
            action = if (state.isRunning) ACTION_PAUSE else ACTION_START_OR_RESUME
        }
        val togglePendingIntent = PendingIntent.getService(
            this,
            11,
            toggleActionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val finishIntent = Intent(this, StudyTimerService::class.java).apply {
            action = ACTION_FINISH_AND_LOG
        }
        val finishPendingIntent = PendingIntent.getService(
            this,
            12,
            finishIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val formattedTime = formatDurationSeconds(state.displaySeconds)
        val statusText = if (state.isRunning) "Focusing · $formattedTime" else "Paused · $formattedTime"
        val title = state.habitName.ifBlank { "Study Timer" }

        return NotificationCompat.Builder(this, NotificationChannels.STUDY_TIMER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_morphic)
            .setContentTitle(title)
            .setContentText(statusText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setContentIntent(contentPendingIntent)
            .addAction(0, if (state.isRunning) "Pause" else "Resume", togglePendingIntent)
            .addAction(0, "Finish & Log", finishPendingIntent)
            .build()
    }

    override fun onDestroy() {
        tickerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val NOTIFICATION_ID = 880_001

        const val ACTION_START_OR_RESUME = "com.morphic.habittracker.timer.START_OR_RESUME"
        const val ACTION_PAUSE = "com.morphic.habittracker.timer.PAUSE"
        const val ACTION_FINISH_AND_LOG = "com.morphic.habittracker.timer.FINISH_AND_LOG"
        const val ACTION_STOP_DISCARD = "com.morphic.habittracker.timer.STOP_DISCARD"

        fun startOrResume(context: Context) {
            val intent = Intent(context, StudyTimerService::class.java).apply {
                action = ACTION_START_OR_RESUME
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun pause(context: Context) {
            val intent = Intent(context, StudyTimerService::class.java).apply {
                action = ACTION_PAUSE
            }
            context.startService(intent)
        }

        fun finishAndLog(context: Context) {
            val intent = Intent(context, StudyTimerService::class.java).apply {
                action = ACTION_FINISH_AND_LOG
            }
            context.startService(intent)
        }

        fun stopAndDiscard(context: Context) {
            val intent = Intent(context, StudyTimerService::class.java).apply {
                action = ACTION_STOP_DISCARD
            }
            context.startService(intent)
        }

        fun formatDurationSeconds(totalSeconds: Long): String {
            val safe = totalSeconds.coerceAtLeast(0L)
            val hours = safe / 3600L
            val minutes = (safe % 3600L) / 60L
            val seconds = safe % 60L
            return if (hours > 0L) {
                String.format(java.util.Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
            }
        }
    }
}
