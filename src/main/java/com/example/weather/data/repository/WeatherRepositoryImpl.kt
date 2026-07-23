package com.example.weather.data.repository

import android.content.Context
import com.example.weather.data.local.dao.AlertDao
import com.example.weather.data.local.dao.LocationDao
import com.example.weather.data.local.dao.WeatherDao
import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.data.local.entity.SavedLocationEntity
import com.example.weather.data.local.entity.WeatherAlertEntity
import com.example.weather.data.remote.WeatherApiService
import com.example.weather.domain.repository.WeatherRepository
import com.example.weather.util.NetworkMonitor
import com.example.weather.data.local.entity.DailyForecastItem
import com.example.weather.data.local.entity.HourlyForecastItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val weatherApiService: WeatherApiService,
    private val weatherDao: WeatherDao,
    private val alertDao: AlertDao,
    private val locationDao: LocationDao
) : WeatherRepository {

    companion object {
        private const val CACHE_TTL_MILLIS = 30L * 60L * 1000L // 30 minutes
        private const val API_KEY = "e20e746c2b48447e8f2123302262307" // WeatherAPI.com key
    }

    override fun getWeatherForLocation(
        latitude: Double,
        longitude: Double,
        locationName: String,
        forceRefresh: Boolean
    ): Flow<Result<CachedWeatherEntity>> = flow {
        val locationKey = "$latitude,$longitude"
        val cachedWeather = weatherDao.getWeatherByLocation(locationKey)

        // ── OFFLINE PATH ──────────────────────────────────────────────────────
        if (!NetworkMonitor.isOnline(context)) {
            if (cachedWeather != null) {
                emit(Result.success(cachedWeather))   // show stale cache
            } else {
                emit(Result.failure(Exception("You are offline and there is no cached data available.")))
            }
            return@flow
        }

        // ── ONLINE PATH ───────────────────────────────────────────────────────
        // Serve valid cache immediately without hitting the network
        if (cachedWeather != null && !forceRefresh && isCacheValid(cachedWeather)) {
            checkAndCreateAlerts(cachedWeather)
            emit(Result.success(cachedWeather))
            return@flow
        }

        try {
            val weatherResponse = weatherApiService.getWeatherForecast(
                key = API_KEY,
                query = "$latitude,$longitude",
                days = 7,
                aqi = "yes",
                alerts = "yes"
            )
            val entity = convertResponseToEntity(
                locationKey = locationKey,
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                response = weatherResponse
            )
            weatherDao.insertOrUpdateWeather(entity)
            checkAndCreateAlerts(entity)
            emit(Result.success(entity))
        } catch (e: Exception) {
            // Network call failed mid-flight — fall back to any cached data
            if (cachedWeather != null) {
                emit(Result.success(cachedWeather))
            } else {
                emit(Result.failure(e))
            }
        }
    }

    override suspend fun refreshWeather(
        latitude: Double,
        longitude: Double,
        locationName: String
    ): Result<CachedWeatherEntity> {
        val locationKey = "$latitude,$longitude"

        // Don't even try the network if offline
        if (!NetworkMonitor.isOnline(context)) {
            val cachedWeather = weatherDao.getWeatherByLocation(locationKey)
            return if (cachedWeather != null) {
                Result.success(cachedWeather)
            } else {
                Result.failure(Exception("You are offline and there is no cached data available."))
            }
        }

        return try {
            val weatherResponse = weatherApiService.getWeatherForecast(
                key = API_KEY,
                query = "$latitude,$longitude",
                days = 7,
                aqi = "yes",
                alerts = "yes"
            )
            val entity = convertResponseToEntity(
                locationKey = locationKey,
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                response = weatherResponse
            )
            weatherDao.insertOrUpdateWeather(entity)
            checkAndCreateAlerts(entity)
            Result.success(entity)
        } catch (e: Exception) {
            val cachedWeather = weatherDao.getWeatherByLocation(locationKey)
            if (cachedWeather != null) Result.success(cachedWeather)
            else Result.failure(e)
        }
    }

    override fun getAllSavedLocations(): Flow<List<SavedLocationEntity>> {
        return locationDao.getAllLocations()
    }

    override fun getDefaultLocation(): Flow<SavedLocationEntity?> {
        return locationDao.getDefaultLocationFlow()
    }

    override suspend fun saveLocation(
        latitude: Double,
        longitude: Double,
        name: String,
        setAsDefault: Boolean
    ) {
        val locationKey = "$latitude,$longitude"
        
        if (setAsDefault) {
            locationDao.clearDefaultLocation()
        }

        locationDao.insertLocation(
            SavedLocationEntity(
                locationKey = locationKey,
                latitude = latitude,
                longitude = longitude,
                name = name,
                isDefault = setAsDefault,
                addedAt = System.currentTimeMillis()
            )
        )
    }

    override fun getWeatherAlerts(locationKey: String): Flow<List<WeatherAlertEntity>> {
        return alertDao.getAlerts(locationKey)
    }

    override suspend fun checkAndCreateAlerts(weather: CachedWeatherEntity) {
        val sixHoursAgo = System.currentTimeMillis() - (6 * 60 * 60 * 1000L)

        suspend fun insertIfNew(alertType: String, message: String, severity: String) {
            val recentCount = alertDao.countRecentAlerts(weather.locationKey, alertType, sixHoursAgo)
            if (recentCount == 0) {
                alertDao.insertAlert(
                    WeatherAlertEntity(
                        locationKey = weather.locationKey,
                        alertType = alertType,
                        message = message,
                        severity = severity,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }

        // Extreme heat (> 35°C)
        if (weather.temperature > 35)
            insertIfNew("EXTREME_HEAT", "Extreme heat: ${weather.temperature.toInt()}°C — stay hydrated and avoid sun", "HIGH")

        // Freezing (< 0°C)
        if (weather.temperature < 0)
            insertIfNew("FREEZING", "Freezing temperatures: ${weather.temperature.toInt()}°C — risk of ice on roads", "HIGH")

        // Extreme cold (< -15°C)
        if (weather.temperature < -15)
            insertIfNew("EXTREME_COLD", "Extreme cold: ${weather.temperature.toInt()}°C — limit time outdoors", "HIGH")

        // Strong wind (> 20 m/s ≈ 72 km/h, gale force)
        if (weather.windSpeed > 20)
            insertIfNew("STRONG_WIND", "Strong winds: ${weather.windSpeed.toInt()} m/s — secure loose objects", "HIGH")

        // High UV (> 6)
        if (weather.uvIndex > 6) {
            val severity = if (weather.uvIndex > 10) "HIGH" else "MEDIUM"
            insertIfNew("HIGH_UV", "High UV index: ${weather.uvIndex.toInt()} — wear sunscreen and cover up", severity)
        }

        // Low visibility (< 2000 m)
        if (weather.visibility < 2000)
            insertIfNew("LOW_VISIBILITY", "Low visibility: ${weather.visibility}m — drive carefully", "MEDIUM")

        // High humidity (> 85%)
        if (weather.humidity > 85)
            insertIfNew("HIGH_HUMIDITY", "High humidity: ${weather.humidity}% — feels hotter than actual temperature", "LOW")

        // Thunderstorm condition
        if (weather.weatherMain.contains("thunder", ignoreCase = true) ||
            weather.weatherMain.contains("storm", ignoreCase = true))
            insertIfNew("THUNDERSTORM", "Thunderstorm alert — avoid open spaces and tall trees", "HIGH")
    }

    override suspend fun markAlertAsRead(alert: WeatherAlertEntity) {
        alertDao.updateAlert(alert.copy(isRead = true))
    }

    override suspend fun cleanupExpiredCache() {
        val expirationTime = System.currentTimeMillis() - (24 * 60 * 60 * 1000) // 24 hours
        weatherDao.deleteExpiredWeather(expirationTime)
    }

    private fun isCacheValid(weather: CachedWeatherEntity): Boolean {
        val age = System.currentTimeMillis() - weather.timestamp
        return age < weather.ttl
    }

    private val json = Json { ignoreUnknownKeys = true }

    private fun convertResponseToEntity(
        locationKey: String,
        latitude: Double,
        longitude: Double,
        locationName: String,
        response: com.example.weather.domain.model.WeatherResponse
    ): CachedWeatherEntity {
        val current = response.current

        val dailyList = response.forecast?.forecastDays?.map { day ->
            DailyForecastItem(
                date = day.date,
                dateEpoch = day.dateEpoch,
                maxTemp = day.dayData.maxTempC,
                minTemp = day.dayData.minTempC,
                avgTemp = day.dayData.avgTempC,
                condition = day.dayData.condition.description,
                humidity = day.dayData.avgHumidity,
                chanceOfRain = day.dayData.chanceOfRain,
                maxWindKph = day.dayData.maxWindKph,
                uvIndex = day.dayData.uvIndex
            )
        } ?: emptyList()

        // Collect hourly data from all forecast days (up to 48 hours)
        val hourlyList = response.forecast?.forecastDays?.flatMap { day ->
            day.hourlyData?.map { hour ->
                HourlyForecastItem(
                    time = hour.time,
                    timeEpoch = hour.timeEpoch,
                    temp = hour.temperature,
                    feelsLike = hour.feelsLike,
                    condition = hour.condition.description,
                    humidity = hour.humidity,
                    windKph = hour.windKph,
                    chanceOfRain = hour.precipitationProbability,
                    isDay = hour.isDay
                )
            } ?: emptyList()
        } ?: emptyList()

        return CachedWeatherEntity(
            locationKey = locationKey,
            latitude = latitude,
            longitude = longitude,
            locationName = locationName,
            temperature = current.temperature,
            feelsLike = current.feelsLike,
            humidity = current.humidity,
            pressure = current.pressureMb.toInt(),
            windSpeed = current.windKph,
            windDegree = current.windDegree,
            cloudiness = current.cloudiness,
            uvIndex = current.uvIndex,
            visibility = (current.visibilityKm * 1000).toInt(),
            weatherMain = current.condition.description,
            weatherDescription = current.condition.description,
            weatherIcon = current.condition.icon,
            dailyForecast = json.encodeToString(dailyList),
            hourlyForecast = json.encodeToString(hourlyList),
            timestamp = System.currentTimeMillis(),
            ttl = CACHE_TTL_MILLIS
        )
    }
}
