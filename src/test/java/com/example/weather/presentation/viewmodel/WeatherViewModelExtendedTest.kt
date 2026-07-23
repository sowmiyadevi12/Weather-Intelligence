package com.example.weather.presentation.viewmodel

import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.domain.repository.WeatherRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WeatherViewModelExtendedTest {

    private lateinit var viewModel: WeatherViewModel
    private val repository: WeatherRepository = mockk()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = WeatherViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ── refreshWeather ──────────────────────────────────────────────────────

    @Test
    fun `refreshWeather success updates weather and clears loading`() = runTest(testDispatcher) {
        val mockWeather = buildWeather(temp = 25f)
        coEvery { repository.refreshWeather(any(), any(), any()) } returns Result.success(mockWeather)

        viewModel.refreshWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.weather)
        assertEquals(25f, state.weather?.temperature)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `refreshWeather failure sets error and clears loading`() = runTest(testDispatcher) {
        coEvery { repository.refreshWeather(any(), any(), any()) } returns
                Result.failure(Exception("Network timeout"))

        viewModel.refreshWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Network timeout", state.error)
    }

    @Test
    fun `refreshWeather clears loading after result`() = runTest(testDispatcher) {
        coEvery { repository.refreshWeather(any(), any(), any()) } returns Result.success(buildWeather())

        viewModel.refreshWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
    }

    // ── loadWeather offline paths ───────────────────────────────────────────

    @Test
    fun `loadWeather with offline error sets isOfflineNoCache when no weather loaded`() =
        runTest(testDispatcher) {
            coEvery {
                repository.getWeatherForLocation(any(), any(), any(), any())
            } returns flowOf(Result.failure(Exception("Device is offline")))

            viewModel.loadWeather(40.7128, -74.0060, "New York")
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isOfflineNoCache)
            assertNull(state.error)   // offline-no-cache suppresses the error string
        }

    @Test
    fun `loadWeather with stale cache sets isOfflineCached`() = runTest(testDispatcher) {
        // timestamp far in the past so TTL is expired
        val staleWeather = buildWeather(
            timestamp = System.currentTimeMillis() - 9_000_000L,
            ttl = 1_800_000L    // 30 min TTL, weather is 2.5 h old → stale
        )
        coEvery {
            repository.getWeatherForLocation(any(), any(), any(), any())
        } returns flowOf(Result.success(staleWeather))

        viewModel.loadWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.weather)
        assertTrue(state.isOfflineCached)
        assertFalse(state.isOfflineNoCache)
    }

    @Test
    fun `loadWeather with fresh cache does not set isOfflineCached`() = runTest(testDispatcher) {
        val freshWeather = buildWeather(
            timestamp = System.currentTimeMillis(),
            ttl = 1_800_000L
        )
        coEvery {
            repository.getWeatherForLocation(any(), any(), any(), any())
        } returns flowOf(Result.success(freshWeather))

        viewModel.loadWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isOfflineCached)
    }

    @Test
    fun `loadWeather non-offline error sets error message not isOfflineNoCache`() =
        runTest(testDispatcher) {
            coEvery {
                repository.getWeatherForLocation(any(), any(), any(), any())
            } returns flowOf(Result.failure(Exception("Server error 500")))

            viewModel.loadWeather(40.7128, -74.0060, "New York")
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isOfflineNoCache)
            assertEquals("Server error 500", state.error)
        }

    // ── clearError ──────────────────────────────────────────────────────────

    @Test
    fun `clearError resets error to null`() = runTest(testDispatcher) {
        coEvery {
            repository.getWeatherForLocation(any(), any(), any(), any())
        } returns flowOf(Result.failure(Exception("Some error")))

        viewModel.loadWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.error)

        viewModel.clearError()
        assertNull(viewModel.uiState.value.error)
    }

    // ── helpers ─────────────────────────────────────────────────────────────

    private fun buildWeather(
        temp: Float = 20f,
        timestamp: Long = System.currentTimeMillis(),
        ttl: Long = 1_800_000L
    ) = CachedWeatherEntity(
        locationKey = "40.7128,-74.0060",
        latitude = 40.7128,
        longitude = -74.0060,
        locationName = "New York",
        temperature = temp,
        feelsLike = temp - 1f,
        humidity = 65,
        pressure = 1013,
        windSpeed = 5f,
        windDegree = 180f,
        cloudiness = 20,
        uvIndex = 5f,
        visibility = 10000,
        weatherMain = "Clear",
        weatherDescription = "clear sky",
        weatherIcon = "01d",
        dailyForecast = "[]",
        timestamp = timestamp,
        ttl = ttl
    )
}

