package com.example.weather.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.weather.data.local.entity.CachedWeatherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateWeather(weather: CachedWeatherEntity)

    @Query("SELECT * FROM cached_weather WHERE locationKey = :locationKey")
    suspend fun getWeatherByLocation(locationKey: String): CachedWeatherEntity?

    @Query("SELECT * FROM cached_weather WHERE locationKey = :locationKey")
    fun getWeatherByLocationFlow(locationKey: String): Flow<CachedWeatherEntity?>

    @Query("SELECT * FROM cached_weather")
    fun getAllWeather(): Flow<List<CachedWeatherEntity>>

    @Query("DELETE FROM cached_weather WHERE locationKey = :locationKey")
    suspend fun deleteWeatherByLocation(locationKey: String)

    @Query("DELETE FROM cached_weather WHERE timestamp < :expirationTime")
    suspend fun deleteExpiredWeather(expirationTime: Long)
}


