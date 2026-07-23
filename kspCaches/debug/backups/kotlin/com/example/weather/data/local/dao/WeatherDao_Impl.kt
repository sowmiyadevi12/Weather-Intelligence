package com.example.weather.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.example.weather.`data`.local.entity.CachedWeatherEntity
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Float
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
public class WeatherDao_Impl(
  __db: RoomDatabase,
) : WeatherDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCachedWeatherEntity: EntityInsertAdapter<CachedWeatherEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfCachedWeatherEntity = object : EntityInsertAdapter<CachedWeatherEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `cached_weather` (`locationKey`,`latitude`,`longitude`,`locationName`,`temperature`,`feelsLike`,`humidity`,`pressure`,`windSpeed`,`windDegree`,`cloudiness`,`uvIndex`,`visibility`,`weatherMain`,`weatherDescription`,`weatherIcon`,`dailyForecast`,`hourlyForecast`,`timestamp`,`ttl`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CachedWeatherEntity) {
        statement.bindText(1, entity.locationKey)
        statement.bindDouble(2, entity.latitude)
        statement.bindDouble(3, entity.longitude)
        statement.bindText(4, entity.locationName)
        statement.bindDouble(5, entity.temperature.toDouble())
        statement.bindDouble(6, entity.feelsLike.toDouble())
        statement.bindLong(7, entity.humidity.toLong())
        statement.bindLong(8, entity.pressure.toLong())
        statement.bindDouble(9, entity.windSpeed.toDouble())
        statement.bindDouble(10, entity.windDegree.toDouble())
        statement.bindLong(11, entity.cloudiness.toLong())
        statement.bindDouble(12, entity.uvIndex.toDouble())
        statement.bindLong(13, entity.visibility.toLong())
        statement.bindText(14, entity.weatherMain)
        statement.bindText(15, entity.weatherDescription)
        statement.bindText(16, entity.weatherIcon)
        statement.bindText(17, entity.dailyForecast)
        val _tmpHourlyForecast: String? = entity.hourlyForecast
        if (_tmpHourlyForecast == null) {
          statement.bindNull(18)
        } else {
          statement.bindText(18, _tmpHourlyForecast)
        }
        statement.bindLong(19, entity.timestamp)
        statement.bindLong(20, entity.ttl)
      }
    }
  }

  public override suspend fun insertOrUpdateWeather(weather: CachedWeatherEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfCachedWeatherEntity.insert(_connection, weather)
  }

  public override suspend fun getWeatherByLocation(locationKey: String): CachedWeatherEntity? {
    val _sql: String = "SELECT * FROM cached_weather WHERE locationKey = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, locationKey)
        val _columnIndexOfLocationKey: Int = getColumnIndexOrThrow(_stmt, "locationKey")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfLocationName: Int = getColumnIndexOrThrow(_stmt, "locationName")
        val _columnIndexOfTemperature: Int = getColumnIndexOrThrow(_stmt, "temperature")
        val _columnIndexOfFeelsLike: Int = getColumnIndexOrThrow(_stmt, "feelsLike")
        val _columnIndexOfHumidity: Int = getColumnIndexOrThrow(_stmt, "humidity")
        val _columnIndexOfPressure: Int = getColumnIndexOrThrow(_stmt, "pressure")
        val _columnIndexOfWindSpeed: Int = getColumnIndexOrThrow(_stmt, "windSpeed")
        val _columnIndexOfWindDegree: Int = getColumnIndexOrThrow(_stmt, "windDegree")
        val _columnIndexOfCloudiness: Int = getColumnIndexOrThrow(_stmt, "cloudiness")
        val _columnIndexOfUvIndex: Int = getColumnIndexOrThrow(_stmt, "uvIndex")
        val _columnIndexOfVisibility: Int = getColumnIndexOrThrow(_stmt, "visibility")
        val _columnIndexOfWeatherMain: Int = getColumnIndexOrThrow(_stmt, "weatherMain")
        val _columnIndexOfWeatherDescription: Int = getColumnIndexOrThrow(_stmt, "weatherDescription")
        val _columnIndexOfWeatherIcon: Int = getColumnIndexOrThrow(_stmt, "weatherIcon")
        val _columnIndexOfDailyForecast: Int = getColumnIndexOrThrow(_stmt, "dailyForecast")
        val _columnIndexOfHourlyForecast: Int = getColumnIndexOrThrow(_stmt, "hourlyForecast")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfTtl: Int = getColumnIndexOrThrow(_stmt, "ttl")
        val _result: CachedWeatherEntity?
        if (_stmt.step()) {
          val _tmpLocationKey: String
          _tmpLocationKey = _stmt.getText(_columnIndexOfLocationKey)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpLocationName: String
          _tmpLocationName = _stmt.getText(_columnIndexOfLocationName)
          val _tmpTemperature: Float
          _tmpTemperature = _stmt.getDouble(_columnIndexOfTemperature).toFloat()
          val _tmpFeelsLike: Float
          _tmpFeelsLike = _stmt.getDouble(_columnIndexOfFeelsLike).toFloat()
          val _tmpHumidity: Int
          _tmpHumidity = _stmt.getLong(_columnIndexOfHumidity).toInt()
          val _tmpPressure: Int
          _tmpPressure = _stmt.getLong(_columnIndexOfPressure).toInt()
          val _tmpWindSpeed: Float
          _tmpWindSpeed = _stmt.getDouble(_columnIndexOfWindSpeed).toFloat()
          val _tmpWindDegree: Float
          _tmpWindDegree = _stmt.getDouble(_columnIndexOfWindDegree).toFloat()
          val _tmpCloudiness: Int
          _tmpCloudiness = _stmt.getLong(_columnIndexOfCloudiness).toInt()
          val _tmpUvIndex: Float
          _tmpUvIndex = _stmt.getDouble(_columnIndexOfUvIndex).toFloat()
          val _tmpVisibility: Int
          _tmpVisibility = _stmt.getLong(_columnIndexOfVisibility).toInt()
          val _tmpWeatherMain: String
          _tmpWeatherMain = _stmt.getText(_columnIndexOfWeatherMain)
          val _tmpWeatherDescription: String
          _tmpWeatherDescription = _stmt.getText(_columnIndexOfWeatherDescription)
          val _tmpWeatherIcon: String
          _tmpWeatherIcon = _stmt.getText(_columnIndexOfWeatherIcon)
          val _tmpDailyForecast: String
          _tmpDailyForecast = _stmt.getText(_columnIndexOfDailyForecast)
          val _tmpHourlyForecast: String?
          if (_stmt.isNull(_columnIndexOfHourlyForecast)) {
            _tmpHourlyForecast = null
          } else {
            _tmpHourlyForecast = _stmt.getText(_columnIndexOfHourlyForecast)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpTtl: Long
          _tmpTtl = _stmt.getLong(_columnIndexOfTtl)
          _result = CachedWeatherEntity(_tmpLocationKey,_tmpLatitude,_tmpLongitude,_tmpLocationName,_tmpTemperature,_tmpFeelsLike,_tmpHumidity,_tmpPressure,_tmpWindSpeed,_tmpWindDegree,_tmpCloudiness,_tmpUvIndex,_tmpVisibility,_tmpWeatherMain,_tmpWeatherDescription,_tmpWeatherIcon,_tmpDailyForecast,_tmpHourlyForecast,_tmpTimestamp,_tmpTtl)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getWeatherByLocationFlow(locationKey: String): Flow<CachedWeatherEntity?> {
    val _sql: String = "SELECT * FROM cached_weather WHERE locationKey = ?"
    return createFlow(__db, false, arrayOf("cached_weather")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, locationKey)
        val _columnIndexOfLocationKey: Int = getColumnIndexOrThrow(_stmt, "locationKey")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfLocationName: Int = getColumnIndexOrThrow(_stmt, "locationName")
        val _columnIndexOfTemperature: Int = getColumnIndexOrThrow(_stmt, "temperature")
        val _columnIndexOfFeelsLike: Int = getColumnIndexOrThrow(_stmt, "feelsLike")
        val _columnIndexOfHumidity: Int = getColumnIndexOrThrow(_stmt, "humidity")
        val _columnIndexOfPressure: Int = getColumnIndexOrThrow(_stmt, "pressure")
        val _columnIndexOfWindSpeed: Int = getColumnIndexOrThrow(_stmt, "windSpeed")
        val _columnIndexOfWindDegree: Int = getColumnIndexOrThrow(_stmt, "windDegree")
        val _columnIndexOfCloudiness: Int = getColumnIndexOrThrow(_stmt, "cloudiness")
        val _columnIndexOfUvIndex: Int = getColumnIndexOrThrow(_stmt, "uvIndex")
        val _columnIndexOfVisibility: Int = getColumnIndexOrThrow(_stmt, "visibility")
        val _columnIndexOfWeatherMain: Int = getColumnIndexOrThrow(_stmt, "weatherMain")
        val _columnIndexOfWeatherDescription: Int = getColumnIndexOrThrow(_stmt, "weatherDescription")
        val _columnIndexOfWeatherIcon: Int = getColumnIndexOrThrow(_stmt, "weatherIcon")
        val _columnIndexOfDailyForecast: Int = getColumnIndexOrThrow(_stmt, "dailyForecast")
        val _columnIndexOfHourlyForecast: Int = getColumnIndexOrThrow(_stmt, "hourlyForecast")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfTtl: Int = getColumnIndexOrThrow(_stmt, "ttl")
        val _result: CachedWeatherEntity?
        if (_stmt.step()) {
          val _tmpLocationKey: String
          _tmpLocationKey = _stmt.getText(_columnIndexOfLocationKey)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpLocationName: String
          _tmpLocationName = _stmt.getText(_columnIndexOfLocationName)
          val _tmpTemperature: Float
          _tmpTemperature = _stmt.getDouble(_columnIndexOfTemperature).toFloat()
          val _tmpFeelsLike: Float
          _tmpFeelsLike = _stmt.getDouble(_columnIndexOfFeelsLike).toFloat()
          val _tmpHumidity: Int
          _tmpHumidity = _stmt.getLong(_columnIndexOfHumidity).toInt()
          val _tmpPressure: Int
          _tmpPressure = _stmt.getLong(_columnIndexOfPressure).toInt()
          val _tmpWindSpeed: Float
          _tmpWindSpeed = _stmt.getDouble(_columnIndexOfWindSpeed).toFloat()
          val _tmpWindDegree: Float
          _tmpWindDegree = _stmt.getDouble(_columnIndexOfWindDegree).toFloat()
          val _tmpCloudiness: Int
          _tmpCloudiness = _stmt.getLong(_columnIndexOfCloudiness).toInt()
          val _tmpUvIndex: Float
          _tmpUvIndex = _stmt.getDouble(_columnIndexOfUvIndex).toFloat()
          val _tmpVisibility: Int
          _tmpVisibility = _stmt.getLong(_columnIndexOfVisibility).toInt()
          val _tmpWeatherMain: String
          _tmpWeatherMain = _stmt.getText(_columnIndexOfWeatherMain)
          val _tmpWeatherDescription: String
          _tmpWeatherDescription = _stmt.getText(_columnIndexOfWeatherDescription)
          val _tmpWeatherIcon: String
          _tmpWeatherIcon = _stmt.getText(_columnIndexOfWeatherIcon)
          val _tmpDailyForecast: String
          _tmpDailyForecast = _stmt.getText(_columnIndexOfDailyForecast)
          val _tmpHourlyForecast: String?
          if (_stmt.isNull(_columnIndexOfHourlyForecast)) {
            _tmpHourlyForecast = null
          } else {
            _tmpHourlyForecast = _stmt.getText(_columnIndexOfHourlyForecast)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpTtl: Long
          _tmpTtl = _stmt.getLong(_columnIndexOfTtl)
          _result = CachedWeatherEntity(_tmpLocationKey,_tmpLatitude,_tmpLongitude,_tmpLocationName,_tmpTemperature,_tmpFeelsLike,_tmpHumidity,_tmpPressure,_tmpWindSpeed,_tmpWindDegree,_tmpCloudiness,_tmpUvIndex,_tmpVisibility,_tmpWeatherMain,_tmpWeatherDescription,_tmpWeatherIcon,_tmpDailyForecast,_tmpHourlyForecast,_tmpTimestamp,_tmpTtl)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllWeather(): Flow<List<CachedWeatherEntity>> {
    val _sql: String = "SELECT * FROM cached_weather"
    return createFlow(__db, false, arrayOf("cached_weather")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfLocationKey: Int = getColumnIndexOrThrow(_stmt, "locationKey")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfLocationName: Int = getColumnIndexOrThrow(_stmt, "locationName")
        val _columnIndexOfTemperature: Int = getColumnIndexOrThrow(_stmt, "temperature")
        val _columnIndexOfFeelsLike: Int = getColumnIndexOrThrow(_stmt, "feelsLike")
        val _columnIndexOfHumidity: Int = getColumnIndexOrThrow(_stmt, "humidity")
        val _columnIndexOfPressure: Int = getColumnIndexOrThrow(_stmt, "pressure")
        val _columnIndexOfWindSpeed: Int = getColumnIndexOrThrow(_stmt, "windSpeed")
        val _columnIndexOfWindDegree: Int = getColumnIndexOrThrow(_stmt, "windDegree")
        val _columnIndexOfCloudiness: Int = getColumnIndexOrThrow(_stmt, "cloudiness")
        val _columnIndexOfUvIndex: Int = getColumnIndexOrThrow(_stmt, "uvIndex")
        val _columnIndexOfVisibility: Int = getColumnIndexOrThrow(_stmt, "visibility")
        val _columnIndexOfWeatherMain: Int = getColumnIndexOrThrow(_stmt, "weatherMain")
        val _columnIndexOfWeatherDescription: Int = getColumnIndexOrThrow(_stmt, "weatherDescription")
        val _columnIndexOfWeatherIcon: Int = getColumnIndexOrThrow(_stmt, "weatherIcon")
        val _columnIndexOfDailyForecast: Int = getColumnIndexOrThrow(_stmt, "dailyForecast")
        val _columnIndexOfHourlyForecast: Int = getColumnIndexOrThrow(_stmt, "hourlyForecast")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfTtl: Int = getColumnIndexOrThrow(_stmt, "ttl")
        val _result: MutableList<CachedWeatherEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CachedWeatherEntity
          val _tmpLocationKey: String
          _tmpLocationKey = _stmt.getText(_columnIndexOfLocationKey)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpLocationName: String
          _tmpLocationName = _stmt.getText(_columnIndexOfLocationName)
          val _tmpTemperature: Float
          _tmpTemperature = _stmt.getDouble(_columnIndexOfTemperature).toFloat()
          val _tmpFeelsLike: Float
          _tmpFeelsLike = _stmt.getDouble(_columnIndexOfFeelsLike).toFloat()
          val _tmpHumidity: Int
          _tmpHumidity = _stmt.getLong(_columnIndexOfHumidity).toInt()
          val _tmpPressure: Int
          _tmpPressure = _stmt.getLong(_columnIndexOfPressure).toInt()
          val _tmpWindSpeed: Float
          _tmpWindSpeed = _stmt.getDouble(_columnIndexOfWindSpeed).toFloat()
          val _tmpWindDegree: Float
          _tmpWindDegree = _stmt.getDouble(_columnIndexOfWindDegree).toFloat()
          val _tmpCloudiness: Int
          _tmpCloudiness = _stmt.getLong(_columnIndexOfCloudiness).toInt()
          val _tmpUvIndex: Float
          _tmpUvIndex = _stmt.getDouble(_columnIndexOfUvIndex).toFloat()
          val _tmpVisibility: Int
          _tmpVisibility = _stmt.getLong(_columnIndexOfVisibility).toInt()
          val _tmpWeatherMain: String
          _tmpWeatherMain = _stmt.getText(_columnIndexOfWeatherMain)
          val _tmpWeatherDescription: String
          _tmpWeatherDescription = _stmt.getText(_columnIndexOfWeatherDescription)
          val _tmpWeatherIcon: String
          _tmpWeatherIcon = _stmt.getText(_columnIndexOfWeatherIcon)
          val _tmpDailyForecast: String
          _tmpDailyForecast = _stmt.getText(_columnIndexOfDailyForecast)
          val _tmpHourlyForecast: String?
          if (_stmt.isNull(_columnIndexOfHourlyForecast)) {
            _tmpHourlyForecast = null
          } else {
            _tmpHourlyForecast = _stmt.getText(_columnIndexOfHourlyForecast)
          }
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpTtl: Long
          _tmpTtl = _stmt.getLong(_columnIndexOfTtl)
          _item = CachedWeatherEntity(_tmpLocationKey,_tmpLatitude,_tmpLongitude,_tmpLocationName,_tmpTemperature,_tmpFeelsLike,_tmpHumidity,_tmpPressure,_tmpWindSpeed,_tmpWindDegree,_tmpCloudiness,_tmpUvIndex,_tmpVisibility,_tmpWeatherMain,_tmpWeatherDescription,_tmpWeatherIcon,_tmpDailyForecast,_tmpHourlyForecast,_tmpTimestamp,_tmpTtl)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteWeatherByLocation(locationKey: String) {
    val _sql: String = "DELETE FROM cached_weather WHERE locationKey = ?"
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

  public override suspend fun deleteExpiredWeather(expirationTime: Long) {
    val _sql: String = "DELETE FROM cached_weather WHERE timestamp < ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, expirationTime)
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
