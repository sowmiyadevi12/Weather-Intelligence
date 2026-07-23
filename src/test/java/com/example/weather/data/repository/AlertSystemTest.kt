package com.example.weather.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.example.weather.data.local.dao.AlertDao
import com.example.weather.data.local.dao.LocationDao
import com.example.weather.data.local.dao.WeatherDao
import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.data.local.entity.WeatherAlertEntity
import com.example.weather.data.remote.WeatherApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AlertSystemTest {

    private lateinit var repository: WeatherRepositoryImpl

    private val networkCapabilities: NetworkCapabilities = mockk(relaxed = true)
    private val activeNetwork: Network = mockk(relaxed = true)
    private val connectivityManager: ConnectivityManager = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private val weatherApiService: WeatherApiService = mockk(relaxed = true)
    private val weatherDao: WeatherDao = mockk(relaxed = true)
    private val alertDao: AlertDao = mockk(relaxed = true)
    private val locationDao: LocationDao = mockk(relaxed = true)

    @Before
    fun setup() {
        every { context.getSystemService(Context.CONNECTIVITY_SERVICE) } returns connectivityManager
        every { connectivityManager.activeNetwork } returns activeNetwork
        every { connectivityManager.getNetworkCapabilities(activeNetwork) } returns networkCapabilities
        every { networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) } returns true
        every { networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) } returns true
        // Default: no recent alerts exist → always insert
        coEvery { alertDao.countRecentAlerts(any(), any(), any()) } returns 0

        repository = WeatherRepositoryImpl(
            context = context,
            weatherApiService = weatherApiService,
            weatherDao = weatherDao,
            alertDao = alertDao,
            locationDao = locationDao
        )
    }

    // ── Threshold tests ───────────────────────────────────────────────────────

    @Test
    fun `extreme heat above 35C triggers EXTREME_HEAT alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(temperature = 36f))
        verifyAlertInserted("EXTREME_HEAT")
    }

    @Test
    fun `temperature at exactly 35C does NOT trigger heat alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(temperature = 35f))
        coVerify(exactly = 0) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `freezing temperature below 0C triggers FREEZING alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(temperature = -1f))
        verifyAlertInserted("FREEZING")
    }

    @Test
    fun `temperature at exactly 0C does NOT trigger freezing alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(temperature = 0f))
        coVerify(exactly = 0) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `extreme cold below -15C triggers both FREEZING and EXTREME_COLD alerts`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(temperature = -16f))
        // Both FREEZING (< 0) and EXTREME_COLD (< -15) should fire
        coVerify(atLeast = 2) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `strong wind above 20 m_s triggers STRONG_WIND alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(windSpeed = 21f))
        verifyAlertInserted("STRONG_WIND")
    }

    @Test
    fun `wind at exactly 20 m_s does NOT trigger wind alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(windSpeed = 20f))
        coVerify(exactly = 0) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `UV index above 6 triggers HIGH_UV alert with MEDIUM severity`() = runTest {
        val slot = slot<WeatherAlertEntity>()
        coEvery { alertDao.insertAlert(capture(slot)) } returns Unit

        repository.checkAndCreateAlerts(buildWeather(uvIndex = 7f))

        assertTrue(slot.isCaptured)
        assertEquals("HIGH_UV", slot.captured.alertType)
        assertEquals("MEDIUM", slot.captured.severity)
    }

    @Test
    fun `UV index above 10 triggers HIGH_UV alert with HIGH severity`() = runTest {
        val slot = slot<WeatherAlertEntity>()
        coEvery { alertDao.insertAlert(capture(slot)) } returns Unit

        repository.checkAndCreateAlerts(buildWeather(uvIndex = 11f))

        assertEquals("HIGH_UV", slot.captured.alertType)
        assertEquals("HIGH", slot.captured.severity)
    }

    @Test
    fun `UV at exactly 6 does NOT trigger UV alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(uvIndex = 6f))
        coVerify(exactly = 0) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `visibility below 2000m triggers LOW_VISIBILITY alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(visibility = 1500))
        verifyAlertInserted("LOW_VISIBILITY")
    }

    @Test
    fun `visibility at exactly 2000m does NOT trigger visibility alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(visibility = 2000))
        coVerify(exactly = 0) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `humidity above 85 percent triggers HIGH_HUMIDITY alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(humidity = 86))
        verifyAlertInserted("HIGH_HUMIDITY")
    }

    @Test
    fun `humidity at exactly 85 percent does NOT trigger humidity alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(humidity = 85))
        coVerify(exactly = 0) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `thunderstorm condition triggers THUNDERSTORM alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(weatherMain = "Thunderstorm"))
        verifyAlertInserted("THUNDERSTORM")
    }

    @Test
    fun `storm condition triggers THUNDERSTORM alert`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(weatherMain = "Heavy Storm"))
        verifyAlertInserted("THUNDERSTORM")
    }

    @Test
    fun `thunderstorm check is case insensitive`() = runTest {
        repository.checkAndCreateAlerts(buildWeather(weatherMain = "THUNDERSTORM"))
        verifyAlertInserted("THUNDERSTORM")
    }

    @Test
    fun `normal weather conditions produce no alerts`() = runTest {
        repository.checkAndCreateAlerts(
            buildWeather(
                temperature = 22f,
                windSpeed = 10f,
                uvIndex = 4f,
                visibility = 10000,
                humidity = 60,
                weatherMain = "Partly Cloudy"
            )
        )
        coVerify(exactly = 0) { alertDao.insertAlert(any()) }
    }

    // ── Deduplication tests ───────────────────────────────────────────────────

    @Test
    fun `alert is not inserted when same type exists within 6 hours`() = runTest {
        coEvery { alertDao.countRecentAlerts(any(), "EXTREME_HEAT", any()) } returns 1

        repository.checkAndCreateAlerts(buildWeather(temperature = 36f))

        coVerify(exactly = 0) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `alert IS inserted when same type has no recent entry`() = runTest {
        coEvery { alertDao.countRecentAlerts(any(), "EXTREME_HEAT", any()) } returns 0

        repository.checkAndCreateAlerts(buildWeather(temperature = 36f))

        coVerify(exactly = 1) { alertDao.insertAlert(any()) }
    }

    @Test
    fun `different alert types are checked independently for deduplication`() = runTest {
        // Heat alert already exists, but wind alert doesn't
        coEvery { alertDao.countRecentAlerts(any(), "EXTREME_HEAT", any()) } returns 1
        coEvery { alertDao.countRecentAlerts(any(), "STRONG_WIND", any()) } returns 0

        repository.checkAndCreateAlerts(buildWeather(temperature = 36f, windSpeed = 25f))

        // Only the wind alert should be inserted
        coVerify(exactly = 1) { alertDao.insertAlert(any()) }
    }

    // ── Alert content tests ───────────────────────────────────────────────────

    @Test
    fun `EXTREME_HEAT alert has correct locationKey and severity`() = runTest {
        val slot = slot<WeatherAlertEntity>()
        coEvery { alertDao.insertAlert(capture(slot)) } returns Unit

        repository.checkAndCreateAlerts(buildWeather(temperature = 40f, locationKey = "51.5,-0.1"))

        assertEquals("51.5,-0.1", slot.captured.locationKey)
        assertEquals("HIGH", slot.captured.severity)
        assertTrue(slot.captured.message.contains("40"))
    }

    @Test
    fun `LOW_VISIBILITY alert message contains visibility value`() = runTest {
        val slot = slot<WeatherAlertEntity>()
        coEvery { alertDao.insertAlert(capture(slot)) } returns Unit

        repository.checkAndCreateAlerts(buildWeather(visibility = 500))

        assertEquals("LOW_VISIBILITY", slot.captured.alertType)
        assertTrue(slot.captured.message.contains("500"))
    }

    @Test
    fun `alert timestamp is approximately current time`() = runTest {
        val before = System.currentTimeMillis()
        val slot = slot<WeatherAlertEntity>()
        coEvery { alertDao.insertAlert(capture(slot)) } returns Unit

        repository.checkAndCreateAlerts(buildWeather(temperature = 40f))

        val after = System.currentTimeMillis()
        assertTrue(slot.captured.timestamp in before..after)
    }

    @Test
    fun `new alert is unread by default`() = runTest {
        val slot = slot<WeatherAlertEntity>()
        coEvery { alertDao.insertAlert(capture(slot)) } returns Unit

        repository.checkAndCreateAlerts(buildWeather(temperature = 40f))

        assertTrue(!slot.captured.isRead)
    }

    // ── markAlertAsRead tests ─────────────────────────────────────────────────

    @Test
    fun `markAlertAsRead calls updateAlert with isRead = true`() = runTest {
        val alert = buildAlert(isRead = false)
        val slot = slot<WeatherAlertEntity>()
        coEvery { alertDao.updateAlert(capture(slot)) } returns Unit

        repository.markAlertAsRead(alert)

        assertTrue(slot.captured.isRead)
        assertEquals(alert.id, slot.captured.id)
    }

    @Test
    fun `markAlertAsRead preserves all other alert fields`() = runTest {
        val alert = buildAlert(alertType = "HIGH_UV", severity = "MEDIUM", message = "UV is high", isRead = false)
        val slot = slot<WeatherAlertEntity>()
        coEvery { alertDao.updateAlert(capture(slot)) } returns Unit

        repository.markAlertAsRead(alert)

        assertEquals("HIGH_UV", slot.captured.alertType)
        assertEquals("MEDIUM", slot.captured.severity)
        assertEquals("UV is high", slot.captured.message)
        assertTrue(slot.captured.isRead)
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private fun verifyAlertInserted(alertType: String) {
        coVerify {
            alertDao.insertAlert(match { it.alertType == alertType })
        }
    }

    private fun buildWeather(
        locationKey: String = "40.7128,-74.0060",
        temperature: Float = 22f,
        windSpeed: Float = 5f,
        uvIndex: Float = 3f,
        visibility: Int = 10000,
        humidity: Int = 60,
        weatherMain: String = "Clear"
    ) = CachedWeatherEntity(
        locationKey = locationKey,
        latitude = 40.7128,
        longitude = -74.0060,
        locationName = "New York",
        temperature = temperature,
        feelsLike = temperature - 1f,
        humidity = humidity,
        pressure = 1013,
        windSpeed = windSpeed,
        windDegree = 0f,
        cloudiness = 10,
        uvIndex = uvIndex,
        visibility = visibility,
        weatherMain = weatherMain,
        weatherDescription = weatherMain.lowercase(),
        weatherIcon = "01d",
        dailyForecast = "[]",
        timestamp = System.currentTimeMillis(),
        ttl = 1_800_000L
    )

    private fun buildAlert(
        id: Int = 1,
        alertType: String = "EXTREME_HEAT",
        severity: String = "HIGH",
        message: String = "Test alert",
        isRead: Boolean = false
    ) = WeatherAlertEntity(
        id = id,
        locationKey = "40.7128,-74.0060",
        alertType = alertType,
        message = message,
        severity = severity,
        timestamp = System.currentTimeMillis(),
        isRead = isRead
    )
}

