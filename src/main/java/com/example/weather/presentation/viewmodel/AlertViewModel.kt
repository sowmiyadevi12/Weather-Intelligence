package com.example.weather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.local.entity.WeatherAlertEntity
import com.example.weather.domain.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AlertUiState(
    val alerts: List<WeatherAlertEntity> = emptyList(),
    val unreadCount: Int = 0
)

@HiltViewModel
class AlertViewModel @Inject constructor(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlertUiState())
    val uiState: StateFlow<AlertUiState> = _uiState.asStateFlow()

    fun loadAlertsForLocation(locationKey: String) {
        viewModelScope.launch {
            repository.getWeatherAlerts(locationKey).collect { alerts ->
                val unreadCount = alerts.count { !it.isRead }
                _uiState.update {
                    it.copy(
                        alerts = alerts,
                        unreadCount = unreadCount
                    )
                }
            }
        }
    }

    fun markAlertAsRead(alert: WeatherAlertEntity) {
        viewModelScope.launch {
            repository.markAlertAsRead(alert)
        }
    }
}

