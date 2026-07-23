package com.example.weather.presentation.viewmodel

import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.domain.repository.WeatherRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

class WeatherViewModelTest {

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

    @Test
    fun `loadWeather updates state with success`() = runTest(testDispatcher) {
        // Arrange
        val mockWeather = CachedWeatherEntity(
            locationKey = "40.7128,-74.0060",
            latitude = 40.7128,
            longitude = -74.0060,
            locationName = "New York",
            temperature = 20f,
            feelsLike = 19f,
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
            timestamp = System.currentTimeMillis(),
            ttl = 1800000
        )

        coEvery {
            repository.getWeatherForLocation(
                latitude = any(),
                longitude = any(),
                locationName = any(),
                forceRefresh = any()
            )
        } returns flowOf(Result.success(mockWeather))

        // Act
        viewModel.loadWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()

        // Assert
        val state = viewModel.uiState.value
        assert(state.weather != null)
        assert(state.weather?.temperature == 20f)
        assert(state.isLoading == false)
        assert(state.error == null)
    }

    @Test
    fun `loadWeather updates state with error`() = runTest(testDispatcher) {
        // Arrange
        coEvery {
            repository.getWeatherForLocation(
                latitude = any(),
                longitude = any(),
                locationName = any(),
                forceRefresh = any()
            )
        } returns flowOf(Result.failure(Exception("API Error")))

        // Act
        viewModel.loadWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()

        // Assert
        val state = viewModel.uiState.value
        assert(state.error != null)
        assert(state.error == "API Error")
        assert(state.isLoading == false)
    }

    @Test
    fun `clearError clears the error state`() = runTest(testDispatcher) {
        // Arrange
        coEvery {
            repository.getWeatherForLocation(
                latitude = any(),
                longitude = any(),
                locationName = any(),
                forceRefresh = any()
            )
        } returns flowOf(Result.failure(Exception("API Error")))

        viewModel.loadWeather(40.7128, -74.0060, "New York")
        advanceUntilIdle()

        // Act
        viewModel.clearError()

        // Assert
        val state = viewModel.uiState.value
        assert(state.error == null)
    }
}

