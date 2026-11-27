package com.morphic.habittracker.domain.usecase

import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import java.time.LocalDate
import javax.inject.Inject

class ToggleCompletionUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val timeProvider: TimeProvider,
) {
    /**
     * Toggles completion for [habitId] on [targetDate] (defaults to logical today).
     * Returns true if the day is now marked completed, false if cleared.
     */
    suspend operator fun invoke(
        habitId: String,
        targetDate: LocalDate? = null,
        note: String? = null,
    ): Boolean {
        val habit = habitRepository.getHabitById(habitId) ?: return false
        val settings = settingsRepository.getSettingsSnapshot()
        val date = targetDate ?: LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
        val epochDay = date.toEpochDay()
        val existing = habitRepository.getCompletion(habitId, epochDay)

        val currentlyMet = existing != null && habit.isMetByValue(existing.value)
        return if (currentlyMet) {
            habitRepository.deleteCompletion(habitId, epochDay)
            false
        } else {
            val newValue = when (habit.type) {
                HabitType.CHECK -> 1
                HabitType.TIMED -> habit.dailyGoalMinutes
            }
            val resolvedNote = note ?: existing?.note
            habitRepository.upsertCompletion(
                habitId = habitId,
                epochDay = epochDay,
                value = newValue,
                note = resolvedNote,
            )
            true
        }
    }
}
