package com.example.weather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.local.entity.SavedLocationEntity
import com.example.weather.domain.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LocationUiState(
    val locations: List<SavedLocationEntity> = emptyList(),
    val defaultLocation: SavedLocationEntity? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    init {
        loadLocations()
    }

    private fun loadLocations() {
        viewModelScope.launch {
            repository.getAllSavedLocations().collect { locations ->
                _uiState.update { it.copy(locations = locations) }
            }
        }

        viewModelScope.launch {
            repository.getDefaultLocation().collect { location ->
                _uiState.update { it.copy(defaultLocation = location) }
            }
        }
    }

    fun saveLocation(
        latitude: Double,
        longitude: Double,
        name: String,
        setAsDefault: Boolean = false
    ) {
        viewModelScope.launch {
            try {
                repository.saveLocation(
                    latitude = latitude,
                    longitude = longitude,
                    name = name,
                    setAsDefault = setAsDefault
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}

