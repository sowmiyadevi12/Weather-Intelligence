package com.example.weather.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.example.weather.`data`.local.dao.AlertDao
import com.example.weather.`data`.local.dao.AlertDao_Impl
import com.example.weather.`data`.local.dao.LocationDao
import com.example.weather.`data`.local.dao.LocationDao_Impl
import com.example.weather.`data`.local.dao.WeatherDao
import com.example.weather.`data`.local.dao.WeatherDao_Impl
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
public class WeatherDatabase_Impl : WeatherDatabase() {
  private val _weatherDao: Lazy<WeatherDao> = lazy {
    WeatherDao_Impl(this)
  }

  private val _alertDao: Lazy<AlertDao> = lazy {
    AlertDao_Impl(this)
  }

  private val _locationDao: Lazy<LocationDao> = lazy {
    LocationDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "8774a681281161e14d870535141a2088", "74aac2897499647ac8f7aee2c414871d") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `cached_weather` (`locationKey` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `locationName` TEXT NOT NULL, `temperature` REAL NOT NULL, `feelsLike` REAL NOT NULL, `humidity` INTEGER NOT NULL, `pressure` INTEGER NOT NULL, `windSpeed` REAL NOT NULL, `windDegree` REAL NOT NULL, `cloudiness` INTEGER NOT NULL, `uvIndex` REAL NOT NULL, `visibility` INTEGER NOT NULL, `weatherMain` TEXT NOT NULL, `weatherDescription` TEXT NOT NULL, `weatherIcon` TEXT NOT NULL, `dailyForecast` TEXT NOT NULL, `hourlyForecast` TEXT, `timestamp` INTEGER NOT NULL, `ttl` INTEGER NOT NULL, PRIMARY KEY(`locationKey`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `weather_alerts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `locationKey` TEXT NOT NULL, `alertType` TEXT NOT NULL, `message` TEXT NOT NULL, `severity` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isRead` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `saved_locations` (`locationKey` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `name` TEXT NOT NULL, `isDefault` INTEGER NOT NULL, `addedAt` INTEGER NOT NULL, PRIMARY KEY(`locationKey`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '8774a681281161e14d870535141a2088')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `cached_weather`")
        connection.execSQL("DROP TABLE IF EXISTS `weather_alerts`")
        connection.execSQL("DROP TABLE IF EXISTS `saved_locations`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsCachedWeather: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCachedWeather.put("locationKey", TableInfo.Column("locationKey", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("latitude", TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("longitude", TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("locationName", TableInfo.Column("locationName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("temperature", TableInfo.Column("temperature", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("feelsLike", TableInfo.Column("feelsLike", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("humidity", TableInfo.Column("humidity", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("pressure", TableInfo.Column("pressure", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("windSpeed", TableInfo.Column("windSpeed", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("windDegree", TableInfo.Column("windDegree", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("cloudiness", TableInfo.Column("cloudiness", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("uvIndex", TableInfo.Column("uvIndex", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("visibility", TableInfo.Column("visibility", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("weatherMain", TableInfo.Column("weatherMain", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("weatherDescription", TableInfo.Column("weatherDescription", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("weatherIcon", TableInfo.Column("weatherIcon", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("dailyForecast", TableInfo.Column("dailyForecast", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("hourlyForecast", TableInfo.Column("hourlyForecast", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCachedWeather.put("ttl", TableInfo.Column("ttl", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCachedWeather: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCachedWeather: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCachedWeather: TableInfo = TableInfo("cached_weather", _columnsCachedWeather, _foreignKeysCachedWeather, _indicesCachedWeather)
        val _existingCachedWeather: TableInfo = read(connection, "cached_weather")
        if (!_infoCachedWeather.equals(_existingCachedWeather)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |cached_weather(com.example.weather.data.local.entity.CachedWeatherEntity).
              | Expected:
              |""".trimMargin() + _infoCachedWeather + """
              |
              | Found:
              |""".trimMargin() + _existingCachedWeather)
        }
        val _columnsWeatherAlerts: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWeatherAlerts.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherAlerts.put("locationKey", TableInfo.Column("locationKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherAlerts.put("alertType", TableInfo.Column("alertType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherAlerts.put("message", TableInfo.Column("message", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherAlerts.put("severity", TableInfo.Column("severity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherAlerts.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeatherAlerts.put("isRead", TableInfo.Column("isRead", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWeatherAlerts: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWeatherAlerts: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWeatherAlerts: TableInfo = TableInfo("weather_alerts", _columnsWeatherAlerts, _foreignKeysWeatherAlerts, _indicesWeatherAlerts)
        val _existingWeatherAlerts: TableInfo = read(connection, "weather_alerts")
        if (!_infoWeatherAlerts.equals(_existingWeatherAlerts)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |weather_alerts(com.example.weather.data.local.entity.WeatherAlertEntity).
              | Expected:
              |""".trimMargin() + _infoWeatherAlerts + """
              |
              | Found:
              |""".trimMargin() + _existingWeatherAlerts)
        }
        val _columnsSavedLocations: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSavedLocations.put("locationKey", TableInfo.Column("locationKey", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedLocations.put("latitude", TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedLocations.put("longitude", TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedLocations.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedLocations.put("isDefault", TableInfo.Column("isDefault", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedLocations.put("addedAt", TableInfo.Column("addedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSavedLocations: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSavedLocations: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSavedLocations: TableInfo = TableInfo("saved_locations", _columnsSavedLocations, _foreignKeysSavedLocations, _indicesSavedLocations)
        val _existingSavedLocations: TableInfo = read(connection, "saved_locations")
        if (!_infoSavedLocations.equals(_existingSavedLocations)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |saved_locations(com.example.weather.data.local.entity.SavedLocationEntity).
              | Expected:
              |""".trimMargin() + _infoSavedLocations + """
              |
              | Found:
              |""".trimMargin() + _existingSavedLocations)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "cached_weather", "weather_alerts", "saved_locations")
  }

  public override fun clearAllTables() {
    super.performClear(false, "cached_weather", "weather_alerts", "saved_locations")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(WeatherDao::class, WeatherDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(AlertDao::class, AlertDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(LocationDao::class, LocationDao_Impl.getRequiredConverters())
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

  public override fun weatherDao(): WeatherDao = _weatherDao.value

  public override fun alertDao(): AlertDao = _alertDao.value

  public override fun locationDao(): LocationDao = _locationDao.value
}
