package com.morphic.habittracker.data.backup

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

/**
 * Version-step JSON migration pipeline for Morphic backup envelopes.
 */
object BackupMigrations {

    fun migrate(
        jsonObject: JsonObject,
        fromVersion: Int,
        toVersion: Int = BackupEnvelope.CURRENT_SCHEMA_VERSION,
    ): JsonObject {
        if (fromVersion < 1) {
            throw BackupException("Invalid backup schema version: $fromVersion")
        }
        if (fromVersion > toVersion) {
            throw UnsupportedBackupVersionException(
                foundVersion = fromVersion,
                maxSupportedVersion = toVersion,
            )
        }
        if (fromVersion == toVersion) return jsonObject

        var current = jsonObject
        var version = fromVersion
        while (version < toVersion) {
            current = migrateSingleStep(current, version)
            version++
        }
        return buildJsonObject {
            current.forEach { (key, value) ->
                if (key == "schemaVersion") {
                    put("schemaVersion", JsonPrimitive(toVersion))
                } else {
                    put(key, value)
                }
            }
        }
    }

    private fun migrateSingleStep(
        jsonObject: JsonObject,
        fromVersion: Int,
    ): JsonObject = when (fromVersion) {
        // Placeholder-free pipeline ready for future schema steps (1 -> 2, 2 -> 3, etc.)
        else -> throw UnsupportedBackupVersionException(
            foundVersion = fromVersion,
            maxSupportedVersion = BackupEnvelope.CURRENT_SCHEMA_VERSION,
        )
    }
}
