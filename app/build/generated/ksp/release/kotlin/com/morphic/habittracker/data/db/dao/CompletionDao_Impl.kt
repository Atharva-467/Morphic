package com.morphic.habittracker.`data`.db.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.morphic.habittracker.`data`.db.entities.CompletionEntity
import javax.`annotation`.processing.Generated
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
public class CompletionDao_Impl(
  __db: RoomDatabase,
) : CompletionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCompletionEntity: EntityInsertAdapter<CompletionEntity>

  private val __updateAdapterOfCompletionEntity: EntityDeleteOrUpdateAdapter<CompletionEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfCompletionEntity = object : EntityInsertAdapter<CompletionEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `completions` (`id`,`habitId`,`epochDay`,`value`,`note`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CompletionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.habitId)
        statement.bindLong(3, entity.epochDay)
        statement.bindLong(4, entity.value.toLong())
        val _tmpNote: String? = entity.note
        if (_tmpNote == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpNote)
        }
      }
    }
    this.__updateAdapterOfCompletionEntity = object : EntityDeleteOrUpdateAdapter<CompletionEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `completions` SET `id` = ?,`habitId` = ?,`epochDay` = ?,`value` = ?,`note` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: CompletionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.habitId)
        statement.bindLong(3, entity.epochDay)
        statement.bindLong(4, entity.value.toLong())
        val _tmpNote: String? = entity.note
        if (_tmpNote == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpNote)
        }
        statement.bindLong(6, entity.id)
      }
    }
  }

  public override suspend fun insert(completion: CompletionEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfCompletionEntity.insertAndReturnId(_connection, completion)
    _result
  }

  public override suspend fun update(completion: CompletionEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfCompletionEntity.handle(_connection, completion)
  }

  public override suspend fun upsertByHabitAndDay(
    habitId: String,
    epochDay: Long,
    `value`: Int,
    note: String?,
  ): Unit = performInTransactionSuspending(__db) {
    super@CompletionDao_Impl.upsertByHabitAndDay(habitId, epochDay, value, note)
  }

  public override fun observeByHabit(habitId: String): Flow<List<CompletionEntity>> {
    val _sql: String = "SELECT * FROM completions WHERE habitId = ? ORDER BY epochDay DESC"
    return createFlow(__db, false, arrayOf("completions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, habitId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfEpochDay: Int = getColumnIndexOrThrow(_stmt, "epochDay")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: MutableList<CompletionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CompletionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: String
          _tmpHabitId = _stmt.getText(_columnIndexOfHabitId)
          val _tmpEpochDay: Long
          _tmpEpochDay = _stmt.getLong(_columnIndexOfEpochDay)
          val _tmpValue: Int
          _tmpValue = _stmt.getLong(_columnIndexOfValue).toInt()
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          _item = CompletionEntity(_tmpId,_tmpHabitId,_tmpEpochDay,_tmpValue,_tmpNote)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<CompletionEntity>> {
    val _sql: String = "SELECT * FROM completions WHERE epochDay BETWEEN ? AND ? ORDER BY epochDay ASC"
    return createFlow(__db, false, arrayOf("completions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startEpochDay)
        _argIndex = 2
        _stmt.bindLong(_argIndex, endEpochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfEpochDay: Int = getColumnIndexOrThrow(_stmt, "epochDay")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: MutableList<CompletionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CompletionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: String
          _tmpHabitId = _stmt.getText(_columnIndexOfHabitId)
          val _tmpEpochDay: Long
          _tmpEpochDay = _stmt.getLong(_columnIndexOfEpochDay)
          val _tmpValue: Int
          _tmpValue = _stmt.getLong(_columnIndexOfValue).toInt()
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          _item = CompletionEntity(_tmpId,_tmpHabitId,_tmpEpochDay,_tmpValue,_tmpNote)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAll(): Flow<List<CompletionEntity>> {
    val _sql: String = "SELECT * FROM completions ORDER BY epochDay DESC"
    return createFlow(__db, false, arrayOf("completions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfEpochDay: Int = getColumnIndexOrThrow(_stmt, "epochDay")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: MutableList<CompletionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CompletionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: String
          _tmpHabitId = _stmt.getText(_columnIndexOfHabitId)
          val _tmpEpochDay: Long
          _tmpEpochDay = _stmt.getLong(_columnIndexOfEpochDay)
          val _tmpValue: Int
          _tmpValue = _stmt.getLong(_columnIndexOfValue).toInt()
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          _item = CompletionEntity(_tmpId,_tmpHabitId,_tmpEpochDay,_tmpValue,_tmpNote)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllOnce(): List<CompletionEntity> {
    val _sql: String = "SELECT * FROM completions ORDER BY epochDay ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfEpochDay: Int = getColumnIndexOrThrow(_stmt, "epochDay")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: MutableList<CompletionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CompletionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: String
          _tmpHabitId = _stmt.getText(_columnIndexOfHabitId)
          val _tmpEpochDay: Long
          _tmpEpochDay = _stmt.getLong(_columnIndexOfEpochDay)
          val _tmpValue: Int
          _tmpValue = _stmt.getLong(_columnIndexOfValue).toInt()
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          _item = CompletionEntity(_tmpId,_tmpHabitId,_tmpEpochDay,_tmpValue,_tmpNote)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getByHabitAndDay(habitId: String, epochDay: Long): CompletionEntity? {
    val _sql: String = "SELECT * FROM completions WHERE habitId = ? AND epochDay = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, habitId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, epochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfEpochDay: Int = getColumnIndexOrThrow(_stmt, "epochDay")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: CompletionEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: String
          _tmpHabitId = _stmt.getText(_columnIndexOfHabitId)
          val _tmpEpochDay: Long
          _tmpEpochDay = _stmt.getLong(_columnIndexOfEpochDay)
          val _tmpValue: Int
          _tmpValue = _stmt.getLong(_columnIndexOfValue).toInt()
          val _tmpNote: String?
          if (_stmt.isNull(_columnIndexOfNote)) {
            _tmpNote = null
          } else {
            _tmpNote = _stmt.getText(_columnIndexOfNote)
          }
          _result = CompletionEntity(_tmpId,_tmpHabitId,_tmpEpochDay,_tmpValue,_tmpNote)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByHabitAndDay(habitId: String, epochDay: Long) {
    val _sql: String = "DELETE FROM completions WHERE habitId = ? AND epochDay = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, habitId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, epochDay)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllCompletions() {
    val _sql: String = "DELETE FROM completions"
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
