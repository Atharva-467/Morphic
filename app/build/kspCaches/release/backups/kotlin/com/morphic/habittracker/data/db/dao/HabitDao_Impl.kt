package com.morphic.habittracker.`data`.db.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.morphic.habittracker.`data`.db.converters.RoomConverters
import com.morphic.habittracker.`data`.db.entities.HabitEntity
import com.morphic.habittracker.domain.model.HabitType
import com.morphic.habittracker.domain.model.ScheduleType
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class HabitDao_Impl(
  __db: RoomDatabase,
) : HabitDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfHabitEntity: EntityUpsertAdapter<HabitEntity>

  private val __roomConverters: RoomConverters = RoomConverters()
  init {
    this.__db = __db
    this.__upsertAdapterOfHabitEntity = EntityUpsertAdapter<HabitEntity>(object : EntityInsertAdapter<HabitEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `habits` (`id`,`name`,`type`,`colorArgb`,`iconKey`,`scheduleType`,`weekdayMask`,`weeklyTarget`,`dailyGoalMinutes`,`archived`,`createdAtEpochDay`) VALUES (?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HabitEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: String = __roomConverters.fromHabitType(entity.type)
        statement.bindText(3, _tmp)
        statement.bindLong(4, entity.colorArgb)
        statement.bindText(5, entity.iconKey)
        val _tmp_1: String = __roomConverters.fromScheduleType(entity.scheduleType)
        statement.bindText(6, _tmp_1)
        statement.bindLong(7, entity.weekdayMask.toLong())
        statement.bindLong(8, entity.weeklyTarget.toLong())
        statement.bindLong(9, entity.dailyGoalMinutes.toLong())
        val _tmp_2: Int = if (entity.archived) 1 else 0
        statement.bindLong(10, _tmp_2.toLong())
        statement.bindLong(11, entity.createdAtEpochDay)
      }
    }, object : EntityDeleteOrUpdateAdapter<HabitEntity>() {
      protected override fun createQuery(): String = "UPDATE `habits` SET `id` = ?,`name` = ?,`type` = ?,`colorArgb` = ?,`iconKey` = ?,`scheduleType` = ?,`weekdayMask` = ?,`weeklyTarget` = ?,`dailyGoalMinutes` = ?,`archived` = ?,`createdAtEpochDay` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: HabitEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: String = __roomConverters.fromHabitType(entity.type)
        statement.bindText(3, _tmp)
        statement.bindLong(4, entity.colorArgb)
        statement.bindText(5, entity.iconKey)
        val _tmp_1: String = __roomConverters.fromScheduleType(entity.scheduleType)
        statement.bindText(6, _tmp_1)
        statement.bindLong(7, entity.weekdayMask.toLong())
        statement.bindLong(8, entity.weeklyTarget.toLong())
        statement.bindLong(9, entity.dailyGoalMinutes.toLong())
        val _tmp_2: Int = if (entity.archived) 1 else 0
        statement.bindLong(10, _tmp_2.toLong())
        statement.bindLong(11, entity.createdAtEpochDay)
        statement.bindText(12, entity.id)
      }
    })
  }

  public override suspend fun upsertHabit(habit: HabitEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfHabitEntity.upsert(_connection, habit)
  }

  public override suspend fun upsertHabits(habits: List<HabitEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfHabitEntity.upsert(_connection, habits)
  }

  public override fun observeActiveHabits(): Flow<List<HabitEntity>> {
    val _sql: String = "SELECT * FROM habits WHERE archived = 0 ORDER BY createdAtEpochDay ASC, name ASC"
    return createFlow(__db, false, arrayOf("habits")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "iconKey")
        val _columnIndexOfScheduleType: Int = getColumnIndexOrThrow(_stmt, "scheduleType")
        val _columnIndexOfWeekdayMask: Int = getColumnIndexOrThrow(_stmt, "weekdayMask")
        val _columnIndexOfWeeklyTarget: Int = getColumnIndexOrThrow(_stmt, "weeklyTarget")
        val _columnIndexOfDailyGoalMinutes: Int = getColumnIndexOrThrow(_stmt, "dailyGoalMinutes")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfCreatedAtEpochDay: Int = getColumnIndexOrThrow(_stmt, "createdAtEpochDay")
        val _result: MutableList<HabitEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HabitEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: HabitType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfType)
          _tmpType = __roomConverters.toHabitType(_tmp)
          val _tmpColorArgb: Long
          _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb)
          val _tmpIconKey: String
          _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
          val _tmpScheduleType: ScheduleType
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfScheduleType)
          _tmpScheduleType = __roomConverters.toScheduleType(_tmp_1)
          val _tmpWeekdayMask: Int
          _tmpWeekdayMask = _stmt.getLong(_columnIndexOfWeekdayMask).toInt()
          val _tmpWeeklyTarget: Int
          _tmpWeeklyTarget = _stmt.getLong(_columnIndexOfWeeklyTarget).toInt()
          val _tmpDailyGoalMinutes: Int
          _tmpDailyGoalMinutes = _stmt.getLong(_columnIndexOfDailyGoalMinutes).toInt()
          val _tmpArchived: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp_2 != 0
          val _tmpCreatedAtEpochDay: Long
          _tmpCreatedAtEpochDay = _stmt.getLong(_columnIndexOfCreatedAtEpochDay)
          _item = HabitEntity(_tmpId,_tmpName,_tmpType,_tmpColorArgb,_tmpIconKey,_tmpScheduleType,_tmpWeekdayMask,_tmpWeeklyTarget,_tmpDailyGoalMinutes,_tmpArchived,_tmpCreatedAtEpochDay)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllHabits(): Flow<List<HabitEntity>> {
    val _sql: String = "SELECT * FROM habits ORDER BY archived ASC, createdAtEpochDay ASC, name ASC"
    return createFlow(__db, false, arrayOf("habits")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "iconKey")
        val _columnIndexOfScheduleType: Int = getColumnIndexOrThrow(_stmt, "scheduleType")
        val _columnIndexOfWeekdayMask: Int = getColumnIndexOrThrow(_stmt, "weekdayMask")
        val _columnIndexOfWeeklyTarget: Int = getColumnIndexOrThrow(_stmt, "weeklyTarget")
        val _columnIndexOfDailyGoalMinutes: Int = getColumnIndexOrThrow(_stmt, "dailyGoalMinutes")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfCreatedAtEpochDay: Int = getColumnIndexOrThrow(_stmt, "createdAtEpochDay")
        val _result: MutableList<HabitEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HabitEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: HabitType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfType)
          _tmpType = __roomConverters.toHabitType(_tmp)
          val _tmpColorArgb: Long
          _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb)
          val _tmpIconKey: String
          _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
          val _tmpScheduleType: ScheduleType
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfScheduleType)
          _tmpScheduleType = __roomConverters.toScheduleType(_tmp_1)
          val _tmpWeekdayMask: Int
          _tmpWeekdayMask = _stmt.getLong(_columnIndexOfWeekdayMask).toInt()
          val _tmpWeeklyTarget: Int
          _tmpWeeklyTarget = _stmt.getLong(_columnIndexOfWeeklyTarget).toInt()
          val _tmpDailyGoalMinutes: Int
          _tmpDailyGoalMinutes = _stmt.getLong(_columnIndexOfDailyGoalMinutes).toInt()
          val _tmpArchived: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp_2 != 0
          val _tmpCreatedAtEpochDay: Long
          _tmpCreatedAtEpochDay = _stmt.getLong(_columnIndexOfCreatedAtEpochDay)
          _item = HabitEntity(_tmpId,_tmpName,_tmpType,_tmpColorArgb,_tmpIconKey,_tmpScheduleType,_tmpWeekdayMask,_tmpWeeklyTarget,_tmpDailyGoalMinutes,_tmpArchived,_tmpCreatedAtEpochDay)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeHabitById(habitId: String): Flow<HabitEntity?> {
    val _sql: String = "SELECT * FROM habits WHERE id = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("habits")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, habitId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "iconKey")
        val _columnIndexOfScheduleType: Int = getColumnIndexOrThrow(_stmt, "scheduleType")
        val _columnIndexOfWeekdayMask: Int = getColumnIndexOrThrow(_stmt, "weekdayMask")
        val _columnIndexOfWeeklyTarget: Int = getColumnIndexOrThrow(_stmt, "weeklyTarget")
        val _columnIndexOfDailyGoalMinutes: Int = getColumnIndexOrThrow(_stmt, "dailyGoalMinutes")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfCreatedAtEpochDay: Int = getColumnIndexOrThrow(_stmt, "createdAtEpochDay")
        val _result: HabitEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: HabitType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfType)
          _tmpType = __roomConverters.toHabitType(_tmp)
          val _tmpColorArgb: Long
          _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb)
          val _tmpIconKey: String
          _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
          val _tmpScheduleType: ScheduleType
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfScheduleType)
          _tmpScheduleType = __roomConverters.toScheduleType(_tmp_1)
          val _tmpWeekdayMask: Int
          _tmpWeekdayMask = _stmt.getLong(_columnIndexOfWeekdayMask).toInt()
          val _tmpWeeklyTarget: Int
          _tmpWeeklyTarget = _stmt.getLong(_columnIndexOfWeeklyTarget).toInt()
          val _tmpDailyGoalMinutes: Int
          _tmpDailyGoalMinutes = _stmt.getLong(_columnIndexOfDailyGoalMinutes).toInt()
          val _tmpArchived: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp_2 != 0
          val _tmpCreatedAtEpochDay: Long
          _tmpCreatedAtEpochDay = _stmt.getLong(_columnIndexOfCreatedAtEpochDay)
          _result = HabitEntity(_tmpId,_tmpName,_tmpType,_tmpColorArgb,_tmpIconKey,_tmpScheduleType,_tmpWeekdayMask,_tmpWeeklyTarget,_tmpDailyGoalMinutes,_tmpArchived,_tmpCreatedAtEpochDay)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getHabitById(habitId: String): HabitEntity? {
    val _sql: String = "SELECT * FROM habits WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, habitId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "iconKey")
        val _columnIndexOfScheduleType: Int = getColumnIndexOrThrow(_stmt, "scheduleType")
        val _columnIndexOfWeekdayMask: Int = getColumnIndexOrThrow(_stmt, "weekdayMask")
        val _columnIndexOfWeeklyTarget: Int = getColumnIndexOrThrow(_stmt, "weeklyTarget")
        val _columnIndexOfDailyGoalMinutes: Int = getColumnIndexOrThrow(_stmt, "dailyGoalMinutes")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfCreatedAtEpochDay: Int = getColumnIndexOrThrow(_stmt, "createdAtEpochDay")
        val _result: HabitEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: HabitType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfType)
          _tmpType = __roomConverters.toHabitType(_tmp)
          val _tmpColorArgb: Long
          _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb)
          val _tmpIconKey: String
          _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
          val _tmpScheduleType: ScheduleType
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfScheduleType)
          _tmpScheduleType = __roomConverters.toScheduleType(_tmp_1)
          val _tmpWeekdayMask: Int
          _tmpWeekdayMask = _stmt.getLong(_columnIndexOfWeekdayMask).toInt()
          val _tmpWeeklyTarget: Int
          _tmpWeeklyTarget = _stmt.getLong(_columnIndexOfWeeklyTarget).toInt()
          val _tmpDailyGoalMinutes: Int
          _tmpDailyGoalMinutes = _stmt.getLong(_columnIndexOfDailyGoalMinutes).toInt()
          val _tmpArchived: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp_2 != 0
          val _tmpCreatedAtEpochDay: Long
          _tmpCreatedAtEpochDay = _stmt.getLong(_columnIndexOfCreatedAtEpochDay)
          _result = HabitEntity(_tmpId,_tmpName,_tmpType,_tmpColorArgb,_tmpIconKey,_tmpScheduleType,_tmpWeekdayMask,_tmpWeeklyTarget,_tmpDailyGoalMinutes,_tmpArchived,_tmpCreatedAtEpochDay)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllHabitsOnce(): List<HabitEntity> {
    val _sql: String = "SELECT * FROM habits ORDER BY createdAtEpochDay ASC, name ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfColorArgb: Int = getColumnIndexOrThrow(_stmt, "colorArgb")
        val _columnIndexOfIconKey: Int = getColumnIndexOrThrow(_stmt, "iconKey")
        val _columnIndexOfScheduleType: Int = getColumnIndexOrThrow(_stmt, "scheduleType")
        val _columnIndexOfWeekdayMask: Int = getColumnIndexOrThrow(_stmt, "weekdayMask")
        val _columnIndexOfWeeklyTarget: Int = getColumnIndexOrThrow(_stmt, "weeklyTarget")
        val _columnIndexOfDailyGoalMinutes: Int = getColumnIndexOrThrow(_stmt, "dailyGoalMinutes")
        val _columnIndexOfArchived: Int = getColumnIndexOrThrow(_stmt, "archived")
        val _columnIndexOfCreatedAtEpochDay: Int = getColumnIndexOrThrow(_stmt, "createdAtEpochDay")
        val _result: MutableList<HabitEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HabitEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpType: HabitType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfType)
          _tmpType = __roomConverters.toHabitType(_tmp)
          val _tmpColorArgb: Long
          _tmpColorArgb = _stmt.getLong(_columnIndexOfColorArgb)
          val _tmpIconKey: String
          _tmpIconKey = _stmt.getText(_columnIndexOfIconKey)
          val _tmpScheduleType: ScheduleType
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfScheduleType)
          _tmpScheduleType = __roomConverters.toScheduleType(_tmp_1)
          val _tmpWeekdayMask: Int
          _tmpWeekdayMask = _stmt.getLong(_columnIndexOfWeekdayMask).toInt()
          val _tmpWeeklyTarget: Int
          _tmpWeeklyTarget = _stmt.getLong(_columnIndexOfWeeklyTarget).toInt()
          val _tmpDailyGoalMinutes: Int
          _tmpDailyGoalMinutes = _stmt.getLong(_columnIndexOfDailyGoalMinutes).toInt()
          val _tmpArchived: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfArchived).toInt()
          _tmpArchived = _tmp_2 != 0
          val _tmpCreatedAtEpochDay: Long
          _tmpCreatedAtEpochDay = _stmt.getLong(_columnIndexOfCreatedAtEpochDay)
          _item = HabitEntity(_tmpId,_tmpName,_tmpType,_tmpColorArgb,_tmpIconKey,_tmpScheduleType,_tmpWeekdayMask,_tmpWeeklyTarget,_tmpDailyGoalMinutes,_tmpArchived,_tmpCreatedAtEpochDay)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setArchived(habitId: String, archived: Boolean) {
    val _sql: String = "UPDATE habits SET archived = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (archived) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 2
        _stmt.bindText(_argIndex, habitId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteHabitById(habitId: String) {
    val _sql: String = "DELETE FROM habits WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, habitId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllHabits() {
    val _sql: String = "DELETE FROM habits"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
