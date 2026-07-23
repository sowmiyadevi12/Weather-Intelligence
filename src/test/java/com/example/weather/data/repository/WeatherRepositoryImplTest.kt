package com.example.weather.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.example.weather.data.local.dao.AlertDao
import com.example.weather.data.local.dao.LocationDao
import com.example.weather.data.local.dao.WeatherDao
import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.data.remote.WeatherApiService
import com.example.weather.domain.model.CurrentWeather
import com.example.weather.domain.model.ForecastData
import com.example.weather.domain.model.LocationInfo
import com.example.weather.domain.model.WeatherCondition
import com.example.weather.domain.model.WeatherResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WeatherRepositoryImplTest {

    private lateinit var repository: WeatherRepositoryImpl

    // Build a context that returns a ConnectivityManager reporting "online"
    private val networkCapabilities: NetworkCapabilities = mockk(relaxed = true)
    private val activeNetwork: Network = mockk(relaxed = true)
    private val connectivityManager: ConnectivityManager = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)

    private val weatherApiService: WeatherApiService = mockk()
    private val weatherDao: WeatherDao = mockk(relaxed = true)
    private val alertDao: AlertDao = mockk(relaxed = true)
    private val locationDao: LocationDao = mockk(relaxed = true)

    @Before
    fun setup() {
        // Make NetworkMonitor.isOnline(context) return true
        every { context.getSystemService(Context.CONNECTIVITY_SERVICE) } returns connectivityManager
        every { connectivityManager.activeNetwork } returns activeNetwork
        every { connectivityManager.getNetworkCapabilities(activeNetwork) } returns networkCapabilities
        every { networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) } returns true
        every { networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) } returns true

        repository = WeatherRepositoryImpl(
            context = context,
            weatherApiService = weatherApiService,
            weatherDao = weatherDao,
            alertDao = alertDao,
            locationDao = locationDao
        )
    }

    @Test
    fun `refreshWeather returns success with valid response`() = runTest {
        val mockResponse = createMockWeatherResponse()
        coEvery { weatherApiService.getWeatherForecast(any(), any(), any(), any(), any()) } answers { mockResponse }

        val result = repository.refreshWeather(40.7128, -74.0060, "New York")

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { weatherDao.insertOrUpdateWeather(any()) }
    }

    @Test
    fun `refreshWeather returns failure on API error`() = runTest {
        coEvery {
            weatherApiService.getWeatherForecast(any(), any(), any(), any(), any())
        } answers { throw Exception("API Error") }
        // No cached data → catch block returns failure
        coEvery { weatherDao.getWeatherByLocation(any()) } returns null

        val result = repository.refreshWeather(40.7128, -74.0060, "New York")

        assertTrue(result.isFailure)
    }

    @Test
    fun `saveLocation with setAsDefault clears existing default then inserts`() = runTest {
        repository.saveLocation(40.7128, -74.0060, "New York", setAsDefault = true)

        coVerify(exactly = 1) { locationDao.clearDefaultLocation() }
        coVerify(exactly = 1) { locationDao.insertLocation(any()) }
    }

    @Test
    fun `saveLocation without setAsDefault does not clear default`() = runTest {
        repository.saveLocation(40.7128, -74.0060, "New York", setAsDefault = false)

        coVerify(exactly = 0) { locationDao.clearDefaultLocation() }
        coVerify(exactly = 1) { locationDao.insertLocation(any()) }
    }

    @Test
    fun `checkAndCreateAlerts creates alert for extreme heat`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(temperature = 36f))  // threshold > 35°C

        coVerify(atLeast = 1) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `checkAndCreateAlerts creates alert for strong wind`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(windSpeed = 25f))   // threshold > 20 m/s

        coVerify(atLeast = 1) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `cleanupExpiredCache calls deleteExpiredWeather on dao`() = runTest {

        repository.cleanupExpiredCache()

        coVerify(exactly = 1) { weatherDao.deleteExpiredWeather(any()) }
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private fun createMockWeatherResponse() = WeatherResponse(
        location = LocationInfo(name = "New York", latitude = 40.7128, longitude = -74.0060),
        current = CurrentWeather(
            temperature = 20f,
            condition = WeatherCondition(description = "Clear", icon = "//cdn.icon.png", code = 1000)
        ),
        forecast = ForecastData(forecastDays = emptyList())
    )

    private fun buildWeather(
        temperature: Float = 20f,
        windSpeed: Float = 5f
    ) = CachedWeatherEntity(
        locationKey = "40.7128,-74.0060",
        latitude = 40.7128,
        longitude = -74.0060,
        locationName = "New York",
        temperature = temperature,
        feelsLike = temperature - 1f,
        humidity = 50,
        pressure = 1013,
        windSpeed = windSpeed,
        windDegree = 0f,
        cloudiness = 0,
        uvIndex = 5f,
        visibility = 10000,
        weatherMain = "Clear",
        weatherDescription = "clear sky",
        weatherIcon = "01d",
        dailyForecast = "[]",
        timestamp = System.currentTimeMillis(),
        ttl = 1800000
    )
}
