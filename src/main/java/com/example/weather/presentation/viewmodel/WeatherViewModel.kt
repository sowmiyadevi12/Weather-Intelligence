package com.example.weather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val weather: CachedWeatherEntity? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastUpdateTime: Long = 0,
    val isOfflineCached: Boolean = false,   // offline but has stale cache to show
    val isOfflineNoCache: Boolean = false   // offline AND no cached data at all
)

class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun loadWeather(
        latitude: Double,
        longitude: Double,
        locationName: String,
        forceRefresh: Boolean = false
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            repository.getWeatherForLocation(
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                forceRefresh = forceRefresh
            ).collect { result ->
                result.onSuccess { weather ->
                    val isStale = System.currentTimeMillis() > weather.timestamp + weather.ttl
                    _uiState.update {
                        it.copy(
                            weather = weather,
                            isLoading = false,
                            isOfflineCached = isStale,
                            isOfflineNoCache = false,
                            lastUpdateTime = System.currentTimeMillis()
                        )
                    }
                }.onFailure { exception ->
                    val isOfflineNoCache = exception.message
                        ?.contains("offline", ignoreCase = true) == true
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOfflineNoCache = isOfflineNoCache,
                            error = if (isOfflineNoCache) null else exception.message ?: "Unknown error"
                        )
                    }
                }
            }
        }
    }

    fun refreshWeather(
        latitude: Double,
        longitude: Double,
        locationName: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val result = repository.refreshWeather(
                latitude = latitude,
                longitude = longitude,
                locationName = locationName
            )

            result.onSuccess { weather ->
                _uiState.update {
                    it.copy(
                        weather = weather,
                        isLoading = false,
                        lastUpdateTime = System.currentTimeMillis()
                    )
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = exception.message ?: "Unknown error"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    companion object {
        private var instance: WeatherViewModel? = null

        fun getInstance(): WeatherViewModel {
            if (instance == null) {
                // For now, use a mock repository
                // In production, this would be injected
                throw RuntimeException("Repository not initialized")
            }
            return instance!!
        }
    }
}

