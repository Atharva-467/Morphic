package com.morphic.habittracker.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.LocalDateTime

class ReminderSchedulerTest {

    @Test
    fun `next trigger schedules same day when reminder time is still in the future`() {
        val now = LocalDateTime.of(2026, 11, 28, 19, 45)
        val next = ReminderScheduler.computeNextTriggerDateTime(now, hour = 20, minute = 0)
        assertEquals(LocalDateTime.of(2026, 11, 28, 20, 0), next)
    }

    @Test
    fun `next trigger advances to tomorrow when reminder time equals or precedes now`() {
        val exact = LocalDateTime.of(2026, 11, 28, 20, 0)
        assertEquals(
            LocalDateTime.of(2026, 11, 29, 20, 0),
            ReminderScheduler.computeNextTriggerDateTime(exact, hour = 20, minute = 0),
        )

        val monthEnd = LocalDateTime.of(2026, 11, 30, 21, 30)
        assertEquals(
            LocalDateTime.of(2026, 12, 1, 8, 0),
            ReminderScheduler.computeNextTriggerDateTime(monthEnd, hour = 8, minute = 0),
        )
    }

    @Test
    fun `request codes are deterministic and distinct between main and snooze alarms`() {
        val mainCode = ReminderScheduler.requestCodeFor(42L)
        val snoozeCode = ReminderScheduler.snoozeRequestCodeFor(42L, "habit-1")

        assertEquals(42, mainCode)
        assertNotEquals(mainCode, snoozeCode)
    }
}
