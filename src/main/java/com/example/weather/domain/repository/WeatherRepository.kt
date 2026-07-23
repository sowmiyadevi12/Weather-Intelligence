package com.example.weather.domain.repository

import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.data.local.entity.SavedLocationEntity
import com.example.weather.data.local.entity.WeatherAlertEntity
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    /**
     * Get weather with offline-first approach
     * Returns cached data first, then fetches fresh data if cache is expired
     */
    fun getWeatherForLocation(
        latitude: Double,
        longitude: Double,
        locationName: String,
        forceRefresh: Boolean = false
    ): Flow<Result<CachedWeatherEntity>>

    /**
     * Manually refresh weather for a location
     */
    suspend fun refreshWeather(
        latitude: Double,
        longitude: Double,
        locationName: String
    ): Result<CachedWeatherEntity>

    /**
     * Get all saved locations
     */
    fun getAllSavedLocations(): Flow<List<SavedLocationEntity>>

    /**
     * Get default location
     */
    fun getDefaultLocation(): Flow<SavedLocationEntity?>

    /**
     * Save a new location
     */
    suspend fun saveLocation(
        latitude: Double,
        longitude: Double,
        name: String,
        setAsDefault: Boolean = false
    )

    /**
     * Get weather alerts for a location
     */
    fun getWeatherAlerts(locationKey: String): Flow<List<WeatherAlertEntity>>

    /**
     * Check for extreme weather and create alerts
     */
    suspend fun checkAndCreateAlerts(weather: CachedWeatherEntity)

    /**
     * Mark alert as read
     */
    suspend fun markAlertAsRead(alert: WeatherAlertEntity)

    /**
     * Delete old cached data
     */
    suspend fun cleanupExpiredCache()
}

