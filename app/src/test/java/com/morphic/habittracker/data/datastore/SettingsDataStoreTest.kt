package com.morphic.habittracker.data.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.morphic.habittracker.domain.model.ThemeMode
import com.morphic.habittracker.domain.model.UserSettings
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.DayOfWeek

class SettingsDataStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun TestScope.createStore(): SettingsDataStore {
        val file = File(tempFolder.newFolder(), "test_settings.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { file },
        )
        return SettingsDataStore(dataStore)
    }

    @Test
    fun defaultSettingsMatchSpecification() = runTest {
        val store = createStore()
        val snapshot = store.getSnapshot()

        assertEquals(ThemeMode.SYSTEM, snapshot.themeMode)
        assertTrue(snapshot.useDynamicColor)
        assertEquals(DayOfWeek.MONDAY, snapshot.weekStartDay)
        assertEquals(0, snapshot.dayRolloverHour)
        assertFalse(snapshot.notificationsEnabled)
        assertTrue(snapshot.backupReminderEnabled)
        assertNull(snapshot.lastBackupEpochDay)
    }

    @Test
    fun updatesPersistAndClampDayRolloverHour() = runTest {
        val store = createStore()

        store.setThemeMode(ThemeMode.DARK)
        store.setUseDynamicColor(false)
        store.setWeekStartDay(DayOfWeek.SUNDAY)
        store.setDayRolloverHour(10) // clamped to 6
        store.setNotificationsEnabled(true)
        store.setBackupReminderEnabled(false)
        store.setLastBackupEpochDay(20_100L)

        val updated = store.getSnapshot()
        assertEquals(ThemeMode.DARK, updated.themeMode)
        assertFalse(updated.useDynamicColor)
        assertEquals(DayOfWeek.SUNDAY, updated.weekStartDay)
        assertEquals(6, updated.dayRolloverHour)
        assertTrue(updated.notificationsEnabled)
        assertFalse(updated.backupReminderEnabled)
        assertEquals(20_100L, updated.lastBackupEpochDay)

        store.setLastBackupEpochDay(null)
        assertNull(store.getSnapshot().lastBackupEpochDay)
    }

    @Test
    fun updateSettingsOverwritesAllFieldsAtomically() = runTest {
        val store = createStore()
        val target = UserSettings(
            themeMode = ThemeMode.LIGHT,
            useDynamicColor = false,
            weekStartDay = DayOfWeek.SATURDAY,
            dayRolloverHour = 4,
            notificationsEnabled = true,
            backupReminderEnabled = false,
            lastBackupEpochDay = 20_500L,
        )

        store.updateSettings(target)

        assertEquals(target, store.getSnapshot())
    }
}
