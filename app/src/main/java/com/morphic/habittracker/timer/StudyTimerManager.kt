package com.morphic.habittracker.timer

import com.morphic.habittracker.core.time.TimeProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

enum class TimerMode {
    COUNTDOWN,
    STOPWATCH,
}

data class StudyTimerSessionState(
    val habitId: String? = null,
    val habitName: String = "",
    val mode: TimerMode = TimerMode.COUNTDOWN,
    val targetSeconds: Long = 25 * 60L,
    val elapsedSeconds: Long = 0L,
    val isRunning: Boolean = false,
) {
    val hasStarted: Boolean
        get() = elapsedSeconds > 0L || isRunning

    val displaySeconds: Long
        get() = when (mode) {
            TimerMode.COUNTDOWN -> (targetSeconds - elapsedSeconds).coerceAtLeast(0L)
            TimerMode.STOPWATCH -> elapsedSeconds
        }

    val progressFraction: Float
        get() {
            if (targetSeconds <= 0L) return 0f
            return (elapsedSeconds.toFloat() / targetSeconds.toFloat()).coerceIn(0f, 1f)
        }

    fun roundedMinutesToLog(): Int {
        if (elapsedSeconds <= 0L) return 0
        return ((elapsedSeconds + 30L) / 60L).toInt().coerceAtLeast(1)
    }
}

/**
 * Deterministic timer state holder driven by [TimeProvider] instants.
 */
@Singleton
class StudyTimerManager @Inject constructor(
    private val timeProvider: TimeProvider,
) {
    private val _state = MutableStateFlow(StudyTimerSessionState())
    val state: StateFlow<StudyTimerSessionState> = _state.asStateFlow()

    private var accumulatedBeforeRunMillis: Long = 0L
    private var runStartedInstant: Instant? = null

    fun prepareSession(
        habitId: String,
        habitName: String,
        targetMinutes: Int,
    ) {
        val current = _state.value
        if (current.habitId == habitId && current.hasStarted) {
            return
        }
        accumulatedBeforeRunMillis = 0L
        runStartedInstant = null
        _state.value = StudyTimerSessionState(
            habitId = habitId,
            habitName = habitName,
            mode = TimerMode.COUNTDOWN,
            targetSeconds = targetMinutes.coerceAtLeast(1) * 60L,
            elapsedSeconds = 0L,
            isRunning = false,
        )
    }

    fun startOrResume() {
        val current = _state.value
        if (current.habitId == null || current.isRunning) return
        runStartedInstant = timeProvider.now()
        _state.update { it.copy(isRunning = true) }
    }

    fun pause() {
        val current = _state.value
        if (!current.isRunning) return
        val started = runStartedInstant
        if (started != null) {
            accumulatedBeforeRunMillis += Duration.between(started, timeProvider.now())
                .toMillis()
                .coerceAtLeast(0L)
        }
        runStartedInstant = null
        _state.update {
            it.copy(
                elapsedSeconds = accumulatedBeforeRunMillis / 1000L,
                isRunning = false,
            )
        }
    }

    fun reset() {
        accumulatedBeforeRunMillis = 0L
        runStartedInstant = null
        _state.update {
            it.copy(
                elapsedSeconds = 0L,
                isRunning = false,
            )
        }
    }

    fun switchMode(mode: TimerMode) {
        _state.update { it.copy(mode = mode) }
    }

    fun tick() {
        val current = _state.value
        if (!current.isRunning) return
        val started = runStartedInstant ?: return
        val totalMillis = accumulatedBeforeRunMillis +
            Duration.between(started, timeProvider.now()).toMillis().coerceAtLeast(0L)
        val elapsedSec = totalMillis / 1000L
        _state.update { it.copy(elapsedSeconds = elapsedSec) }
    }

    fun clearSession() {
        accumulatedBeforeRunMillis = 0L
        runStartedInstant = null
        _state.value = StudyTimerSessionState()
    }
}
