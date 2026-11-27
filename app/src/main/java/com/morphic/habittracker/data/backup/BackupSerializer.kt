package com.morphic.habittracker.data.backup

import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupSerializer @Inject constructor(
    private val json: Json,
) {
    fun encode(envelope: BackupEnvelope): String {
        return json.encodeToString(BackupEnvelope.serializer(), envelope)
    }

    fun decodeAndMigrate(rawJson: String): BackupEnvelope {
        if (rawJson.isBlank()) {
            throw BackupException("Backup file is empty.")
        }
        val rootElement = try {
            json.parseToJsonElement(rawJson)
        } catch (t: Throwable) {
            throw BackupException("Selected file is not valid JSON.", t)
        }

        val rootObject = try {
            rootElement.jsonObject
        } catch (t: Throwable) {
            throw BackupException("Backup root must be a JSON object.", t)
        }

        val schemaVersion = rootObject["schemaVersion"]
            ?.jsonPrimitive
            ?.intOrNull
            ?: throw BackupException("Missing or invalid 'schemaVersion' field.")

        val migratedObject = BackupMigrations.migrate(
            jsonObject = rootObject,
            fromVersion = schemaVersion,
            toVersion = BackupEnvelope.CURRENT_SCHEMA_VERSION,
        )

        val envelope = try {
            json.decodeFromJsonElement(BackupEnvelope.serializer(), migratedObject)
        } catch (t: Throwable) {
            throw BackupException("Backup payload is malformed or incomplete.", t)
        }

        validateEnvelope(envelope)
        return envelope
    }

    private fun validateEnvelope(envelope: BackupEnvelope) {
        // Validate every record eagerly before previewing or touching Room
        envelope.payload.habits.forEach { it.toDomain() }
        envelope.payload.completions.forEach { it.toDomain() }
        envelope.payload.reminders.forEach { it.toDomain() }
    }

    fun exportCsv(
        habits: List<Habit>,
        completions: List<Completion>,
    ): String {
        val habitsById = habits.associateBy { it.id }
        val sortedCompletions = completions.sortedWith(compareBy({ it.epochDay }, { it.habitId }))

        return buildString {
            appendLine("habitId,habitName,habitType,date,epochDay,value,note")
            for (completion in sortedCompletions) {
                val habit = habitsById[completion.habitId]
                val dateIso = LocalDate.ofEpochDay(completion.epochDay).toString()
                append(csvCell(completion.habitId))
                append(',')
                append(csvCell(habit?.name.orEmpty()))
                append(',')
                append(csvCell(habit?.type?.name.orEmpty()))
                append(',')
                append(csvCell(dateIso))
                append(',')
                append(completion.epochDay)
                append(',')
                append(completion.value)
                append(',')
                appendLine(csvCell(completion.note.orEmpty()))
            }
        }
    }

    private fun csvCell(raw: String): String {
        val needsQuotes = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
        if (!needsQuotes) return raw
        return "\"${raw.replace("\"", "\"\"")}\""
    }
}
