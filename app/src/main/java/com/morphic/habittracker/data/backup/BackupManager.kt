package com.morphic.habittracker.data.backup

import android.content.Context
import android.net.Uri
import com.morphic.habittracker.BuildConfig
import com.morphic.habittracker.core.di.IoDispatcher
import com.morphic.habittracker.core.time.LogicalDateCalculator
import com.morphic.habittracker.core.time.TimeProvider
import com.morphic.habittracker.domain.repository.HabitRepository
import com.morphic.habittracker.domain.repository.SettingsRepository
import com.morphic.habittracker.notifications.ReminderScheduler
import com.morphic.habittracker.ui.components.BackupImportMode
import com.morphic.habittracker.ui.components.BackupSummary
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val backupSerializer: BackupSerializer,
    private val reminderScheduler: ReminderScheduler,
    private val timeProvider: TimeProvider,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun exportJsonToUri(uri: Uri): Result<BackupSummary> = withContext(ioDispatcher) {
        runCatching {
            val settings = settingsRepository.getSettingsSnapshot()
            val logicalToday = LogicalDateCalculator.today(timeProvider, settings.dayRolloverHour)
            val updatedSettings = settings.copy(lastBackupEpochDay = logicalToday.toEpochDay())

            val envelope = buildEnvelope(updatedSettings)
            val jsonText = backupSerializer.encode(envelope)

            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(jsonText.toByteArray(StandardCharsets.UTF_8))
                stream.flush()
            } ?: throw BackupException("Could not open destination file for writing.")

            settingsRepository.setLastBackupEpochDay(logicalToday.toEpochDay())
            envelope.toSummary(timeProvider.zoneId())
        }
    }

    suspend fun exportCsvToUri(uri: Uri): Result<Int> = withContext(ioDispatcher) {
        runCatching {
            val habits = habitRepository.getAllHabitsOnce()
            val completions = habitRepository.getAllCompletionsOnce()
            val csvText = backupSerializer.exportCsv(habits, completions)

            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(csvText.toByteArray(StandardCharsets.UTF_8))
                stream.flush()
            } ?: throw BackupException("Could not open destination CSV file for writing.")

            completions.size
        }
    }

    suspend fun parseBackupFromUri(uri: Uri): Result<ParsedBackup> = withContext(ioDispatcher) {
        runCatching {
            val rawJson = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes().toString(StandardCharsets.UTF_8)
            } ?: throw BackupException("Could not read selected backup file.")

            val envelope = backupSerializer.decodeAndMigrate(rawJson)
            ParsedBackup(
                envelope = envelope,
                summary = envelope.toSummary(timeProvider.zoneId()),
            )
        }
    }

    suspend fun applyImport(
        envelope: BackupEnvelope,
        mode: BackupImportMode,
    ): Result<BackupSummary> = withContext(ioDispatcher) {
        runCatching {
            // Safety net: snapshot current database & settings before applying import
            writePreImportSnapshot()

            val habits = envelope.payload.habits.map { it.toDomain() }
            val completions = envelope.payload.completions.map { it.toDomain() }
            val reminders = envelope.payload.reminders.map { it.toDomain() }
            val importedSettings = envelope.payload.settings.toDomain()

            when (mode) {
                BackupImportMode.REPLACE_ALL -> {
                    habitRepository.replaceAllData(habits, completions, reminders)
                    settingsRepository.updateSettings(importedSettings)
                }
                BackupImportMode.MERGE -> {
                    habitRepository.mergeBackupData(habits, completions, reminders)
                }
            }

            reminderScheduler.reconcileAllReminders()
            envelope.toSummary(timeProvider.zoneId())
        }
    }

    private suspend fun buildEnvelope(
        settingsSnapshot: com.morphic.habittracker.domain.model.UserSettings,
    ): BackupEnvelope {
        val habits = habitRepository.getAllHabitsOnce().map { it.toBackupHabit() }
        val completions = habitRepository.getAllCompletionsOnce().map { it.toBackupCompletion() }
        val reminders = habitRepository.getAllRemindersOnce().map { it.toBackupReminder() }

        return BackupEnvelope(
            schemaVersion = BackupEnvelope.CURRENT_SCHEMA_VERSION,
            exportedAtIso = timeProvider.now().toString(),
            appVersionName = BuildConfig.VERSION_NAME,
            payload = BackupPayload(
                habits = habits,
                completions = completions,
                reminders = reminders,
                settings = settingsSnapshot.toBackupSettings(),
            ),
        )
    }

    private suspend fun writePreImportSnapshot() {
        val currentSettings = settingsRepository.getSettingsSnapshot()
        val snapshotEnvelope = buildEnvelope(currentSettings)
        val snapshotJson = backupSerializer.encode(snapshotEnvelope)

        val snapshotDir = File(context.filesDir, SNAPSHOT_DIR_NAME)
        if (!snapshotDir.exists()) {
            snapshotDir.mkdirs()
        }
        val timestamp = timeProvider.now().toEpochMilli()
        val snapshotFile = File(snapshotDir, "pre_import_$timestamp.json")
        snapshotFile.writeText(snapshotJson, StandardCharsets.UTF_8)

        // Retain the 5 most recent pre-import snapshots
        val existingSnapshots = snapshotDir.listFiles()
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
        existingSnapshots.drop(MAX_RETAINED_SNAPSHOTS).forEach { old -> old.delete() }
    }

    companion object {
        private const val SNAPSHOT_DIR_NAME = "snapshots"
        private const val MAX_RETAINED_SNAPSHOTS = 5
    }
}
