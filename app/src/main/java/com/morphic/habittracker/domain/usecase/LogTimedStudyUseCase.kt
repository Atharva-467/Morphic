package com.morphic.habittracker.domain.usecase

import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import java.time.LocalDate
import javax.inject.Inject

class LogTimedStudyUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val timeProvider: TimeProvider,
) {
    suspend fun addMinutes(
        habitId: String,
        minutesToAdd: Int,
        targetDate: LocalDate? = null,
        note: String? = null,
    ) {
        require(minutesToAdd > 0) { "minutesToAdd must be > 0, got $minutesToAdd" }
        val settings = settingsRepository.getSettingsSnapshot()
        val date = targetDate ?: LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
        val epochDay = date.toEpochDay()
        val existing = habitRepository.getCompletion(habitId, epochDay)
        val updatedTotal = (existing?.value ?: 0) + minutesToAdd
        val resolvedNote = note?.takeIf { it.isNotBlank() } ?: existing?.note

        habitRepository.upsertCompletion(
            habitId = habitId,
            epochDay = epochDay,
            value = updatedTotal,
            note = resolvedNote,
        )
    }

    suspend fun setMinutes(
        habitId: String,
        totalMinutes: Int,
        targetDate: LocalDate? = null,
        note: String? = null,
    ) {
        val settings = settingsRepository.getSettingsSnapshot()
        val date = targetDate ?: LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
        val epochDay = date.toEpochDay()
        val trimmedNote = note?.trim()?.takeIf { it.isNotEmpty() }

        if (totalMinutes <= 0 && trimmedNote == null) {
            habitRepository.deleteCompletion(habitId, epochDay)
        } else {
            habitRepository.upsertCompletion(
                habitId = habitId,
                epochDay = epochDay,
                value = totalMinutes.coerceAtLeast(0),
                note = trimmedNote,
            )
        }
    }
}
