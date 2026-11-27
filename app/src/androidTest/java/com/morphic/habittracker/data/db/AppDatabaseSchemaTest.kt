package com.morphic.habittracker.data.db

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseSchemaTest {

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test
    fun createVersion1DatabaseFromExportedSchema() {
        helper.createDatabase(TEST_DB, 1).use { db ->
            assertTrue(db.isOpen)
            db.execSQL(
                """
                INSERT INTO habits (
                    id, name, type, colorArgb, iconKey, scheduleType,
                    weekdayMask, weeklyTarget, dailyGoalMinutes, archived, createdAtEpochDay
                ) VALUES (
                    'schema-test-1', 'DSA Practice', 'TIMED', 4283063254, 'code', 'DAILY',
                    127, 7, 45, 0, 20000
                )
                """.trimIndent()
            )
            db.query("SELECT COUNT(*) FROM habits").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.getInt(0) == 1)
            }
        }
    }

    companion object {
        private const val TEST_DB = "morphic_schema_migration_test.db"
    }
}
