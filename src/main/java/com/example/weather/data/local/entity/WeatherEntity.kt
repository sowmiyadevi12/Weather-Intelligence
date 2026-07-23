package com.example.weather.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "cached_weather")
data class CachedWeatherEntity(
    @PrimaryKey
    val locationKey: String, // "lat,lon"
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val temperature: Float,
    val feelsLike: Float,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Float,
    val windDegree: Float,
    val cloudiness: Int,
    val uvIndex: Float,
    val visibility: Int,
    val weatherMain: String,
    val weatherDescription: String,
    val weatherIcon: String,
    val dailyForecast: String, // JSON serialized list of DailyWeather
    val hourlyForecast: String? = null, // JSON serialized list of HourlyWeather
    val timestamp: Long,
    val ttl: Long // Time to live in milliseconds (30 minutes = 1800000)
)

@Entity(tableName = "weather_alerts")
data class WeatherAlertEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val locationKey: String,
    val alertType: String, // "EXTREME_TEMP", "SEVERE_WIND", "HIGH_UV"
    val message: String,
    val severity: String, // "HIGH", "MEDIUM", "LOW"
    val timestamp: Long,
    val isRead: Boolean = false
)

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey
    val locationKey: String,
    val latitude: Double,
    val longitude: Double,
    val name: String,
    val isDefault: Boolean = false,
    val addedAt: Long
)

