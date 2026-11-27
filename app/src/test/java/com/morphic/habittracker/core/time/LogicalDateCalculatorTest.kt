package com.morphic.habittracker.core.time

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class LogicalDateCalculatorTest {

    private val zone = ZoneId.of("America/New_York")

    private fun clockAt(year: Int, month: Int, day: Int, hour: Int, minute: Int): Clock {
        val instant = LocalDateTime.of(year, month, day, hour, minute)
            .atZone(zone)
            .toInstant()
        return Clock.fixed(instant, zone)
    }

    @Test
    fun `midnight rollover returns calendar date at any hour`() {
        val clock = clockAt(2026, 11, 28, 0, 15)
        assertEquals(LocalDate.of(2026, 11, 28), LogicalDateCalculator.today(clock, rolloverHour = 0))
        assertFalse(LogicalDateCalculator.isInRolloverWindow(clock, rolloverHour = 0))
    }

    @Test
    fun `before rollover hour counts toward previous logical date`() {
        val clock = clockAt(2026, 11, 28, 3, 59)
        assertEquals(LocalDate.of(2026, 11, 27), LogicalDateCalculator.today(clock, rolloverHour = 4))
        assertTrue(LogicalDateCalculator.isInRolloverWindow(clock, rolloverHour = 4))
    }

    @Test
    fun `exactly at rollover hour advances to current calendar date`() {
        val clock = clockAt(2026, 11, 28, 4, 0)
        assertEquals(LocalDate.of(2026, 11, 28), LogicalDateCalculator.today(clock, rolloverHour = 4))
        assertFalse(LogicalDateCalculator.isInRolloverWindow(clock, rolloverHour = 4))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects negative rollover hour`() {
        val clock = clockAt(2026, 11, 28, 10, 0)
        LogicalDateCalculator.today(clock, rolloverHour = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects rollover hour above six`() {
        val clock = clockAt(2026, 11, 28, 10, 0)
        LogicalDateCalculator.today(clock, rolloverHour = 7)
    }
}
