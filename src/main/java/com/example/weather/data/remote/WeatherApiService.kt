package com.example.weather.data.remote

import com.example.weather.domain.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    /**
     * Get weather for a location using WeatherAPI.com
     * @param query City name, coordinates, IP address, or zipcode
     * @param key API key for WeatherAPI.com
     * @param aqi Include air quality data (yes/no)
     */
    @GET("current.json")
    suspend fun getCurrentWeather(
        @Query("key") key: String,
        @Query("q") query: String,
        @Query("aqi") aqi: String = "yes"
    ): WeatherResponse

    /**
     * Get weather forecast for a location
     * @param query City name, coordinates, IP address, or zipcode
     * @param key API key for WeatherAPI.com
     * @param days Number of days (1-10)
     * @param aqi Include air quality data
     * @param alerts Include weather alerts
     */
    @GET("forecast.json")
    suspend fun getWeatherForecast(
        @Query("key") key: String,
        @Query("q") query: String,
        @Query("days") days: Int = 7,
        @Query("aqi") aqi: String = "yes",
        @Query("alerts") alerts: String = "yes"
    ): WeatherResponse
}

