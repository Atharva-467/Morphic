package com.morphic.habittracker.core.time

import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Pure Kotlin calculator for logical calendar dates accounting for user-configured day rollover hour.
 *
 * When [rolloverHour] is 4 (meaning 4:00 AM), times from 00:00 through 03:59 still count toward
 * the previous calendar day.
 */
object LogicalDateCalculator {

    const val MIN_ROLLOVER_HOUR: Int = 0
    const val MAX_ROLLOVER_HOUR: Int = 6

    fun today(clock: Clock, rolloverHour: Int): LocalDate {
        val dateTime = LocalDateTime.ofInstant(clock.instant(), clock.zone)
        return logicalDateFor(dateTime, rolloverHour)
    }

    fun today(timeProvider: TimeProvider, rolloverHour: Int): LocalDate {
        return today(timeProvider.clock, rolloverHour)
    }

    fun logicalDateFor(dateTime: LocalDateTime, rolloverHour: Int): LocalDate {
        require(rolloverHour in MIN_ROLLOVER_HOUR..MAX_ROLLOVER_HOUR) {
            "rolloverHour must be between $MIN_ROLLOVER_HOUR and $MAX_ROLLOVER_HOUR, got $rolloverHour"
        }
        val calendarDate = dateTime.toLocalDate()
        return if (dateTime.hour < rolloverHour) {
            calendarDate.minusDays(1)
        } else {
            calendarDate
        }
    }

    fun isInRolloverWindow(clock: Clock, rolloverHour: Int): Boolean {
        require(rolloverHour in MIN_ROLLOVER_HOUR..MAX_ROLLOVER_HOUR) {
            "rolloverHour must be between $MIN_ROLLOVER_HOUR and $MAX_ROLLOVER_HOUR, got $rolloverHour"
        }
        if (rolloverHour == 0) return false
        val dateTime = LocalDateTime.ofInstant(clock.instant(), clock.zone)
        return dateTime.hour < rolloverHour
    }
}
