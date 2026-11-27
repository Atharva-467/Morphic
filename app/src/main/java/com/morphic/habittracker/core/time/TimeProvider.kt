package com.morphic.habittracker.core.time

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Injectable abstraction over system time to keep business logic and ViewModels deterministic.
 */
interface TimeProvider {
    val clock: Clock
    fun now(): Instant = clock.instant()
    fun zoneId(): ZoneId = clock.zone
    fun localDateTime(): LocalDateTime = LocalDateTime.ofInstant(now(), zoneId())
    fun localDate(): LocalDate = localDateTime().toLocalDate()
}

@Singleton
class SystemTimeProvider @Inject constructor(
    override val clock: Clock,
) : TimeProvider
