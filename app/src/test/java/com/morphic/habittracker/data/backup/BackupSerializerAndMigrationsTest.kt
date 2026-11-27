package com.morphic.habittracker.data.backup

import com.morphic.habittracker.domain.model.Completion
import com.morphic.habittracker.domain.model.Habit
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ReminderTime
import com.morphic.habittracker.domain.model.ScheduleType
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.domain.model.UserSettings
import com.morphic.habittracker.domain.model.WeekdayMask
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class BackupSerializerAndMigrationsTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
        explicitNulls = false
    }

    private val serializer = BackupSerializer(json)

    @Test
    fun `json export and import round trip preserves habits, completions, reminders, and settings`() {
        val habit = Habit(
            id = "uuid-dsa-1",
            name = "DSA Practice",
            type = HabitType.TIMED,
            colorArgb = 0xFF4A5BD6,
            iconKey = "code",
            scheduleType = ScheduleType.WEEKDAYS,
            weekdayMask = WeekdayMask.fromDays(listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)),
            weeklyTarget = 2,
            dailyGoalMinutes = 45,
            archived = false,
            createdAtEpochDay = 20_000L,
        )
        val completion = Completion(
            habitId = habit.id,
            epochDay = 20_010L,
            value = 60,
            note = "Graphs & \"Dijkstra\", part 1",
        )
        val reminder = ReminderTime(
            habitId = habit.id,
            hour = 20,
            minute = 30,
            enabled = true,
        )
        val settings = UserSettings(
            themeMode = ThemeMode.DARK,
            useDynamicColor = false,
            weekStartDay = DayOfWeek.SUNDAY,
            dayRolloverHour = 4,
            notificationsEnabled = true,
            backupReminderEnabled = false,
            lastBackupEpochDay = 20_010L,
        )

        val envelope = BackupEnvelope(
            schemaVersion = BackupEnvelope.CURRENT_SCHEMA_VERSION,
            exportedAtIso = "2026-11-28T00:00:00Z",
            appVersionName = "1.0.0",
            payload = BackupPayload(
                habits = listOf(habit.toBackupHabit()),
                completions = listOf(completion.toBackupCompletion()),
                reminders = listOf(reminder.toBackupReminder()),
                settings = settings.toBackupSettings(),
            ),
        )

        val encoded = serializer.encode(envelope)
        val decoded = serializer.decodeAndMigrate(encoded)

        assertEquals(1, decoded.schemaVersion)
        assertEquals(habit, decoded.payload.habits.single().toDomain())
        assertEquals(completion.copy(id = 0L), decoded.payload.completions.single().toDomain())
        assertEquals(reminder.copy(id = 0L), decoded.payload.reminders.single().toDomain())
        assertEquals(settings, decoded.payload.settings.toDomain())
    }

    @Test(expected = UnsupportedBackupVersionException::class)
    fun `rejects unknown future schema version cleanly`() {
        val futureJson = """
            {
              "schemaVersion": 99,
              "exportedAtIso": "2028-01-01T00:00:00Z",
              "appVersionName": "9.0.0",
              "payload": {}
            }
        """.trimIndent()
        serializer.decodeAndMigrate(futureJson)
    }

    @Test(expected = BackupException::class)
    fun `rejects corrupt or truncated json`() {
        serializer.decodeAndMigrate("{ \"schemaVersion\": 1, \"payload\": ")
    }

    @Test(expected = BackupException::class)
    fun `rejects empty backup file`() {
        serializer.decodeAndMigrate("   ")
    }

    @Test(expected = BackupException::class)
    fun `rejects invalid habit fields inside payload`() {
        val invalidHabitJson = """
            {
              "schemaVersion": 1,
              "exportedAtIso": "2026-11-28T00:00:00Z",
              "appVersionName": "1.0.0",
              "payload": {
                "habits": [
                  {
                    "id": "id-1",
                    "name": "Bad Goal",
                    "type": "TIMED",
                    "colorArgb": 4283063254,
                    "iconKey": "code",
                    "scheduleType": "DAILY",
                    "weekdayMask": 127,
                    "weeklyTarget": 7,
                    "dailyGoalMinutes": 0,
                    "archived": false,
                    "createdAtEpochDay": 20000
                  }
                ]
              }
            }
        """.trimIndent()
        serializer.decodeAndMigrate(invalidHabitJson)
    }

    @Test
    fun `migrations returns v1 object unchanged and rejects schemaVersion below 1`() {
        val obj = buildJsonObject {
            put("schemaVersion", JsonPrimitive(1))
        }
        val migrated = BackupMigrations.migrate(obj, fromVersion = 1, toVersion = 1)
        assertEquals(1, migrated["schemaVersion"]?.jsonPrimitive?.int)

        val failedZero = runCatching { BackupMigrations.migrate(obj, fromVersion = 0, toVersion = 1) }
        assertTrue(failedZero.isFailure)
    }

    @Test
    fun `csv export escapes commas and quotes properly`() {
        val habit = Habit(
            id = "h1",
            name = "Read, Reflect",
            type = HabitType.CHECK,
            colorArgb = 0xFF00897B,
            iconKey = "book",
            scheduleType = ScheduleType.DAILY,
            weekdayMask = WeekdayMask.ALL_DAYS,
            weeklyTarget = 7,
            dailyGoalMinutes = 1,
            archived = false,
            createdAtEpochDay = LocalDate.of(2026, 11, 20).toEpochDay(),
        )
        val completion = Completion(
            habitId = "h1",
            epochDay = LocalDate.of(2026, 11, 28).toEpochDay(),
            value = 1,
            note = "Chapter \"One\", great insights",
        )

        val csv = serializer.exportCsv(listOf(habit), listOf(completion))
        val lines = csv.trim().lines()

        assertEquals("habitId,habitName,habitType,date,epochDay,value,note", lines[0])
        assertEquals(
            "h1,\"Read, Reflect\",CHECK,2026-11-28,${completion.epochDay},1,\"Chapter \"\"One\"\", great insights\"",
            lines[1],
        )
    }
}
