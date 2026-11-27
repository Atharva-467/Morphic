package com.morphic.habittracker.timer

import com.morphic.habittracker.core.time.TimeProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class StudyTimerManagerTest {

    private class MutableClock(private var current: Instant) : Clock() {
        override fun getZone(): ZoneId = ZoneId.of("UTC")
        override fun withZone(zone: ZoneId): Clock = this
        override fun instant(): Instant = current
        fun advanceSeconds(seconds: Long) {
            current = current.plusSeconds(seconds)
        }
    }

    @Test
    fun `countdown and stopwatch compute elapsed time deterministically across pause and resume`() {
        val clock = MutableClock(Instant.parse("2026-11-28T10:00:00Z"))
        val manager = StudyTimerManager(object : TimeProvider {
            override val clock: Clock = clock
        })

        manager.prepareSession(habitId = "h1", habitName = "DSA", targetMinutes = 25)
        assertEquals(1500L, manager.state.value.displaySeconds)
        assertFalse(manager.state.value.isRunning)

        manager.startOrResume()
        clock.advanceSeconds(90)
        manager.tick()
        assertEquals(90L, manager.state.value.elapsedSeconds)
        assertEquals(1410L, manager.state.value.displaySeconds)

        // Pause for 5 minutes — paused wall time must not count
        manager.pause()
        clock.advanceSeconds(300)
        manager.tick()
        assertEquals(90L, manager.state.value.elapsedSeconds)

        // Switch to stopwatch & resume for 35 seconds -> total 125s -> rounds to 2 minutes
        manager.switchMode(TimerMode.STOPWATCH)
        manager.startOrResume()
        clock.advanceSeconds(35)
        manager.tick()
        assertEquals(125L, manager.state.value.elapsedSeconds)
        assertEquals(125L, manager.state.value.displaySeconds)
        assertEquals(2, manager.state.value.roundedMinutesToLog())
        assertTrue(manager.state.value.hasStarted)

        manager.reset()
        assertEquals(0L, manager.state.value.elapsedSeconds)
        assertFalse(manager.state.value.hasStarted)
    }

    @Test
    fun `short session rounds up to at least one minute when finished`() {
        val clock = MutableClock(Instant.parse("2026-11-28T10:00:00Z"))
        val manager = StudyTimerManager(object : TimeProvider {
            override val clock: Clock = clock
        })

        manager.prepareSession(habitId = "h1", habitName = "DSA", targetMinutes = 15)
        manager.startOrResume()
        clock.advanceSeconds(12)
        manager.tick()
        assertEquals(1, manager.state.value.roundedMinutesToLog())
    }
}
