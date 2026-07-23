package com.example.weather.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.weather.`data`.local.entity.WeatherAlertEntity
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
public class AlertDao_Impl(
  __db: RoomDatabase,
) : AlertDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfWeatherAlertEntity: EntityInsertAdapter<WeatherAlertEntity>

  private val __deleteAdapterOfWeatherAlertEntity: EntityDeleteOrUpdateAdapter<WeatherAlertEntity>

  private val __updateAdapterOfWeatherAlertEntity: EntityDeleteOrUpdateAdapter<WeatherAlertEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfWeatherAlertEntity = object : EntityInsertAdapter<WeatherAlertEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `weather_alerts` (`id`,`locationKey`,`alertType`,`message`,`severity`,`timestamp`,`isRead`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WeatherAlertEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.locationKey)
        statement.bindText(3, entity.alertType)
        statement.bindText(4, entity.message)
        statement.bindText(5, entity.severity)
        statement.bindLong(6, entity.timestamp)
        val _tmp: Int = if (entity.isRead) 1 else 0
        statement.bindLong(7, _tmp.toLong())
      }
    }
    this.__deleteAdapterOfWeatherAlertEntity = object : EntityDeleteOrUpdateAdapter<WeatherAlertEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `weather_alerts` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WeatherAlertEntity) {
        statement.bindLong(1, entity.id.toLong())
      }
    }
    this.__updateAdapterOfWeatherAlertEntity = object : EntityDeleteOrUpdateAdapter<WeatherAlertEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `weather_alerts` SET `id` = ?,`locationKey` = ?,`alertType` = ?,`message` = ?,`severity` = ?,`timestamp` = ?,`isRead` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WeatherAlertEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.locationKey)
        statement.bindText(3, entity.alertType)
        statement.bindText(4, entity.message)
        statement.bindText(5, entity.severity)
        statement.bindLong(6, entity.timestamp)
        val _tmp: Int = if (entity.isRead) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.id.toLong())
      }
    }
  }

  public override suspend fun insertAlert(alert: WeatherAlertEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfWeatherAlertEntity.insert(_connection, alert)
  }

  public override suspend fun deleteAlert(alert: WeatherAlertEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWeatherAlertEntity.handle(_connection, alert)
  }

  public override suspend fun updateAlert(alert: WeatherAlertEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfWeatherAlertEntity.handle(_connection, alert)
  }

  public override fun getAlerts(locationKey: String): Flow<List<WeatherAlertEntity>> {
    val _sql: String = "SELECT * FROM weather_alerts WHERE locationKey = ? ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("weather_alerts")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, locationKey)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLocationKey: Int = getColumnIndexOrThrow(_stmt, "locationKey")
        val _columnIndexOfAlertType: Int = getColumnIndexOrThrow(_stmt, "alertType")
        val _columnIndexOfMessage: Int = getColumnIndexOrThrow(_stmt, "message")
        val _columnIndexOfSeverity: Int = getColumnIndexOrThrow(_stmt, "severity")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfIsRead: Int = getColumnIndexOrThrow(_stmt, "isRead")
        val _result: MutableList<WeatherAlertEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WeatherAlertEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpLocationKey: String
          _tmpLocationKey = _stmt.getText(_columnIndexOfLocationKey)
          val _tmpAlertType: String
          _tmpAlertType = _stmt.getText(_columnIndexOfAlertType)
          val _tmpMessage: String
          _tmpMessage = _stmt.getText(_columnIndexOfMessage)
          val _tmpSeverity: String
          _tmpSeverity = _stmt.getText(_columnIndexOfSeverity)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpIsRead: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsRead).toInt()
          _tmpIsRead = _tmp != 0
          _item = WeatherAlertEntity(_tmpId,_tmpLocationKey,_tmpAlertType,_tmpMessage,_tmpSeverity,_tmpTimestamp,_tmpIsRead)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countRecentAlerts(
    locationKey: String,
    alertType: String,
    since: Long,
  ): Int {
    val _sql: String = "SELECT COUNT(*) FROM weather_alerts WHERE locationKey = ? AND alertType = ? AND timestamp > ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, locationKey)
        _argIndex = 2
        _stmt.bindText(_argIndex, alertType)
        _argIndex = 3
        _stmt.bindLong(_argIndex, since)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteOldAlerts(cutoffTime: Long) {
    val _sql: String = "DELETE FROM weather_alerts WHERE timestamp < ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, cutoffTime)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markAsRead(alertId: Int) {
    val _sql: String = "UPDATE weather_alerts SET isRead = 1 WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, alertId.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteRecentAlertsByType(
    locationKey: String,
    alertType: String,
    since: Long,
  ) {
    val _sql: String = "DELETE FROM weather_alerts WHERE locationKey = ? AND alertType = ? AND timestamp > ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, locationKey)
        _argIndex = 2
        _stmt.bindText(_argIndex, alertType)
        _argIndex = 3
        _stmt.bindLong(_argIndex, since)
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
