package com.morphic.habittracker.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.morphic.habittracker.`data`.db.dao.CompletionDao
import com.morphic.habittracker.`data`.db.dao.CompletionDao_Impl
import com.morphic.habittracker.`data`.db.dao.HabitDao
import com.morphic.habittracker.`data`.db.dao.HabitDao_Impl
import com.morphic.habittracker.`data`.db.dao.ReminderTimeDao
import com.morphic.habittracker.`data`.db.dao.ReminderTimeDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _habitDao: Lazy<HabitDao> = lazy {
    HabitDao_Impl(this)
  }

  private val _completionDao: Lazy<CompletionDao> = lazy {
    CompletionDao_Impl(this)
  }

  private val _reminderTimeDao: Lazy<ReminderTimeDao> = lazy {
    ReminderTimeDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "a62610621cc59ea01b924a821e64a148", "a9f96bc75adbaf11079866deb232a006") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `habits` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `type` TEXT NOT NULL, `colorArgb` INTEGER NOT NULL, `iconKey` TEXT NOT NULL, `scheduleType` TEXT NOT NULL, `weekdayMask` INTEGER NOT NULL, `weeklyTarget` INTEGER NOT NULL, `dailyGoalMinutes` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `createdAtEpochDay` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `completions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `habitId` TEXT NOT NULL, `epochDay` INTEGER NOT NULL, `value` INTEGER NOT NULL, `note` TEXT, FOREIGN KEY(`habitId`) REFERENCES `habits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_completions_habitId_epochDay` ON `completions` (`habitId`, `epochDay`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `reminder_times` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `habitId` TEXT NOT NULL, `hour` INTEGER NOT NULL, `minute` INTEGER NOT NULL, `enabled` INTEGER NOT NULL, FOREIGN KEY(`habitId`) REFERENCES `habits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_reminder_times_habitId` ON `reminder_times` (`habitId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'a62610621cc59ea01b924a821e64a148')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `habits`")
        connection.execSQL("DROP TABLE IF EXISTS `completions`")
        connection.execSQL("DROP TABLE IF EXISTS `reminder_times`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsHabits: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHabits.put("id", TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("type", TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("colorArgb", TableInfo.Column("colorArgb", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("iconKey", TableInfo.Column("iconKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("scheduleType", TableInfo.Column("scheduleType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("weekdayMask", TableInfo.Column("weekdayMask", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("weeklyTarget", TableInfo.Column("weeklyTarget", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("dailyGoalMinutes", TableInfo.Column("dailyGoalMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("archived", TableInfo.Column("archived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("createdAtEpochDay", TableInfo.Column("createdAtEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHabits: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHabits: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoHabits: TableInfo = TableInfo("habits", _columnsHabits, _foreignKeysHabits, _indicesHabits)
        val _existingHabits: TableInfo = read(connection, "habits")
        if (!_infoHabits.equals(_existingHabits)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |habits(com.morphic.habittracker.data.db.entities.HabitEntity).
              | Expected:
              |""".trimMargin() + _infoHabits + """
              |
              | Found:
              |""".trimMargin() + _existingHabits)
        }
        val _columnsCompletions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCompletions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCompletions.put("habitId", TableInfo.Column("habitId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCompletions.put("epochDay", TableInfo.Column("epochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCompletions.put("value", TableInfo.Column("value", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCompletions.put("note", TableInfo.Column("note", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCompletions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysCompletions.add(TableInfo.ForeignKey("habits", "CASCADE", "NO ACTION", listOf("habitId"), listOf("id")))
        val _indicesCompletions: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCompletions.add(TableInfo.Index("index_completions_habitId_epochDay", true, listOf("habitId", "epochDay"), listOf("ASC", "ASC")))
        val _infoCompletions: TableInfo = TableInfo("completions", _columnsCompletions, _foreignKeysCompletions, _indicesCompletions)
        val _existingCompletions: TableInfo = read(connection, "completions")
        if (!_infoCompletions.equals(_existingCompletions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |completions(com.morphic.habittracker.data.db.entities.CompletionEntity).
              | Expected:
              |""".trimMargin() + _infoCompletions + """
              |
              | Found:
              |""".trimMargin() + _existingCompletions)
        }
        val _columnsReminderTimes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsReminderTimes.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminderTimes.put("habitId", TableInfo.Column("habitId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminderTimes.put("hour", TableInfo.Column("hour", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminderTimes.put("minute", TableInfo.Column("minute", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminderTimes.put("enabled", TableInfo.Column("enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysReminderTimes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysReminderTimes.add(TableInfo.ForeignKey("habits", "CASCADE", "NO ACTION", listOf("habitId"), listOf("id")))
        val _indicesReminderTimes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesReminderTimes.add(TableInfo.Index("index_reminder_times_habitId", false, listOf("habitId"), listOf("ASC")))
        val _infoReminderTimes: TableInfo = TableInfo("reminder_times", _columnsReminderTimes, _foreignKeysReminderTimes, _indicesReminderTimes)
        val _existingReminderTimes: TableInfo = read(connection, "reminder_times")
        if (!_infoReminderTimes.equals(_existingReminderTimes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |reminder_times(com.morphic.habittracker.data.db.entities.ReminderTimeEntity).
              | Expected:
              |""".trimMargin() + _infoReminderTimes + """
              |
              | Found:
              |""".trimMargin() + _existingReminderTimes)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "habits", "completions", "reminder_times")
  }

  public override fun clearAllTables() {
    super.performClear(true, "habits", "completions", "reminder_times")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(HabitDao::class, HabitDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(CompletionDao::class, CompletionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ReminderTimeDao::class, ReminderTimeDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun habitDao(): HabitDao = _habitDao.value

  public override fun completionDao(): CompletionDao = _completionDao.value

  public override fun reminderTimeDao(): ReminderTimeDao = _reminderTimeDao.value
}
