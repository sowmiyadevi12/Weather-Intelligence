package com.example.weather.data.local.entity

import kotlinx.serialization.Serializable

@Serializable
data class HourlyForecastItem(
    val time: String,
    val timeEpoch: Long,
    val temp: Float,
    val feelsLike: Float,
    val condition: String,
    val humidity: Int,
    val windKph: Float,
    val chanceOfRain: Float = 0f,
    val isDay: Int = 1
)

@Serializable
data class DailyForecastItem(
    val date: String,
    val dateEpoch: Long,
    val maxTemp: Float,
    val minTemp: Float,
    val avgTemp: Float,
    val condition: String,
    val humidity: Float,
    val chanceOfRain: Int = 0,
    val maxWindKph: Float = 0f,
    val uvIndex: Float = 0f
)

