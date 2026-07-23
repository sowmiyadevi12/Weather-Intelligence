package com.example.weather.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.weather.`data`.local.entity.SavedLocationEntity
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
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
public class LocationDao_Impl(
  __db: RoomDatabase,
) : LocationDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSavedLocationEntity: EntityInsertAdapter<SavedLocationEntity>

  private val __deleteAdapterOfSavedLocationEntity: EntityDeleteOrUpdateAdapter<SavedLocationEntity>

  private val __updateAdapterOfSavedLocationEntity: EntityDeleteOrUpdateAdapter<SavedLocationEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSavedLocationEntity = object : EntityInsertAdapter<SavedLocationEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `saved_locations` (`locationKey`,`latitude`,`longitude`,`name`,`isDefault`,`addedAt`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavedLocationEntity) {
        statement.bindText(1, entity.locationKey)
        statement.bindDouble(2, entity.latitude)
        statement.bindDouble(3, entity.longitude)
        statement.bindText(4, entity.name)
        val _tmp: Int = if (entity.isDefault) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.addedAt)
      }
    }
    this.__deleteAdapterOfSavedLocationEntity = object : EntityDeleteOrUpdateAdapter<SavedLocationEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `saved_locations` WHERE `locationKey` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SavedLocationEntity) {
        statement.bindText(1, entity.locationKey)
      }
    }
    this.__updateAdapterOfSavedLocationEntity = object : EntityDeleteOrUpdateAdapter<SavedLocationEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `saved_locations` SET `locationKey` = ?,`latitude` = ?,`longitude` = ?,`name` = ?,`isDefault` = ?,`addedAt` = ? WHERE `locationKey` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SavedLocationEntity) {
        statement.bindText(1, entity.locationKey)
        statement.bindDouble(2, entity.latitude)
        statement.bindDouble(3, entity.longitude)
        statement.bindText(4, entity.name)
        val _tmp: Int = if (entity.isDefault) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.addedAt)
        statement.bindText(7, entity.locationKey)
      }
    }
  }

  public override suspend fun insertLocation(location: SavedLocationEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSavedLocationEntity.insert(_connection, location)
  }

  public override suspend fun deleteLocation(location: SavedLocationEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfSavedLocationEntity.handle(_connection, location)
  }

  public override suspend fun updateLocation(location: SavedLocationEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfSavedLocationEntity.handle(_connection, location)
  }

  public override fun getAllLocations(): Flow<List<SavedLocationEntity>> {
    val _sql: String = "SELECT * FROM saved_locations"
    return createFlow(__db, false, arrayOf("saved_locations")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfLocationKey: Int = getColumnIndexOrThrow(_stmt, "locationKey")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "isDefault")
        val _columnIndexOfAddedAt: Int = getColumnIndexOrThrow(_stmt, "addedAt")
        val _result: MutableList<SavedLocationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavedLocationEntity
          val _tmpLocationKey: String
          _tmpLocationKey = _stmt.getText(_columnIndexOfLocationKey)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          val _tmpAddedAt: Long
          _tmpAddedAt = _stmt.getLong(_columnIndexOfAddedAt)
          _item = SavedLocationEntity(_tmpLocationKey,_tmpLatitude,_tmpLongitude,_tmpName,_tmpIsDefault,_tmpAddedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getDefaultLocationFlow(): Flow<SavedLocationEntity?> {
    val _sql: String = "SELECT * FROM saved_locations WHERE isDefault = 1 LIMIT 1"
    return createFlow(__db, false, arrayOf("saved_locations")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfLocationKey: Int = getColumnIndexOrThrow(_stmt, "locationKey")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "isDefault")
        val _columnIndexOfAddedAt: Int = getColumnIndexOrThrow(_stmt, "addedAt")
        val _result: SavedLocationEntity?
        if (_stmt.step()) {
          val _tmpLocationKey: String
          _tmpLocationKey = _stmt.getText(_columnIndexOfLocationKey)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          val _tmpAddedAt: Long
          _tmpAddedAt = _stmt.getLong(_columnIndexOfAddedAt)
          _result = SavedLocationEntity(_tmpLocationKey,_tmpLatitude,_tmpLongitude,_tmpName,_tmpIsDefault,_tmpAddedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLocation(locationKey: String): SavedLocationEntity? {
    val _sql: String = "SELECT * FROM saved_locations WHERE locationKey = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, locationKey)
        val _columnIndexOfLocationKey: Int = getColumnIndexOrThrow(_stmt, "locationKey")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "isDefault")
        val _columnIndexOfAddedAt: Int = getColumnIndexOrThrow(_stmt, "addedAt")
        val _result: SavedLocationEntity?
        if (_stmt.step()) {
          val _tmpLocationKey: String
          _tmpLocationKey = _stmt.getText(_columnIndexOfLocationKey)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          val _tmpAddedAt: Long
          _tmpAddedAt = _stmt.getLong(_columnIndexOfAddedAt)
          _result = SavedLocationEntity(_tmpLocationKey,_tmpLatitude,_tmpLongitude,_tmpName,_tmpIsDefault,_tmpAddedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearDefaultLocation() {
    val _sql: String = "UPDATE saved_locations SET isDefault = 0 WHERE isDefault = 1"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setAsDefault(locationKey: String) {
    val _sql: String = "UPDATE saved_locations SET isDefault = 1 WHERE locationKey = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, locationKey)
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
