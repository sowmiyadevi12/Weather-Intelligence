package com.example.weather.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// WeatherAPI.com Response Structure
@Serializable
data class WeatherResponse(
    @SerialName("location")
    val location: LocationInfo,
    @SerialName("current")
    val current: CurrentWeather,
    @SerialName("forecast")
    val forecast: ForecastData? = null
)

@Serializable
data class LocationInfo(
    @SerialName("name")
    val name: String,
    @SerialName("region")
    val region: String = "",
    @SerialName("country")
    val country: String = "",
    @SerialName("lat")
    val latitude: Double,
    @SerialName("lon")
    val longitude: Double,
    @SerialName("tz_id")
    val timeZoneId: String = "",
    @SerialName("localtime_epoch")
    val localtimeEpoch: Long = 0,
    @SerialName("localtime")
    val localtime: String = ""
)

@Serializable
data class CurrentWeather(
    @SerialName("last_updated_epoch")
    val lastUpdatedEpoch: Long = 0,
    @SerialName("last_updated")
    val lastUpdated: String = "",
    @SerialName("temp_c")
    val temperature: Float,
    @SerialName("temp_f")
    val temperatureF: Float = 0f,
    @SerialName("is_day")
    val isDay: Int = 0,
    @SerialName("condition")
    val condition: WeatherCondition,
    @SerialName("wind_kph")
    val windKph: Float = 0f,
    @SerialName("wind_mph")
    val windMph: Float = 0f,
    @SerialName("wind_degree")
    val windDegree: Float = 0f,
    @SerialName("wind_dir")
    val windDir: String = "",
    @SerialName("pressure_mb")
    val pressureMb: Float = 0f,
    @SerialName("pressure_in")
    val pressureIn: Float = 0f,
    @SerialName("precip_mm")
    val precipMm: Float = 0f,
    @SerialName("precip_in")
    val precipIn: Float = 0f,
    @SerialName("humidity")
    val humidity: Int = 0,
    @SerialName("cloud")
    val cloudiness: Int = 0,
    @SerialName("feelslike_c")
    val feelsLike: Float = 0f,
    @SerialName("feelslike_f")
    val feelsLikeF: Float = 0f,
    @SerialName("vis_km")
    val visibilityKm: Float = 0f,
    @SerialName("vis_miles")
    val visibilityMiles: Float = 0f,
    @SerialName("uv")
    val uvIndex: Float = 0f,
    @SerialName("gust_kph")
    val gustKph: Float = 0f,
    @SerialName("gust_mph")
    val gustMph: Float = 0f
)

@Serializable
data class WeatherCondition(
    @SerialName("text")
    val description: String,
    @SerialName("icon")
    val icon: String,
    @SerialName("code")
    val code: Int
)

@Serializable
data class ForecastData(
    @SerialName("forecastday")
    val forecastDays: List<ForecastDay>
)

@Serializable
data class ForecastDay(
    @SerialName("date")
    val date: String,
    @SerialName("date_epoch")
    val dateEpoch: Long,
    @SerialName("day")
    val dayData: DayData,
    @SerialName("astro")
    val astro: AstroData? = null,
    @SerialName("hour")
    val hourlyData: List<HourlyWeather>? = null
)

@Serializable
data class DayData(
    @SerialName("maxtemp_c")
    val maxTempC: Float,
    @SerialName("maxtemp_f")
    val maxTempF: Float = 0f,
    @SerialName("mintemp_c")
    val minTempC: Float,
    @SerialName("mintemp_f")
    val minTempF: Float = 0f,
    @SerialName("avgtemp_c")
    val avgTempC: Float,
    @SerialName("avgtemp_f")
    val avgTempF: Float = 0f,
    @SerialName("maxwind_kph")
    val maxWindKph: Float = 0f,
    @SerialName("maxwind_mph")
    val maxWindMph: Float = 0f,
    @SerialName("totalprecip_mm")
    val totalPrecipMm: Float = 0f,
    @SerialName("totalprecip_in")
    val totalPrecipIn: Float = 0f,
    @SerialName("total_snow_cm")
    val totalSnowCm: Float = 0f,
    @SerialName("avg_vis_km")
    val avgVisKm: Float = 0f,
    @SerialName("avg_vis_miles")
    val avgVisMiles: Float = 0f,
    @SerialName("avg_humidity")
    val avgHumidity: Float = 0f,
    @SerialName("daily_will_it_rain")
    val willItRain: Int = 0,
    @SerialName("daily_chance_of_rain")
    val chanceOfRain: Int = 0,
    @SerialName("daily_will_it_snow")
    val willItSnow: Int = 0,
    @SerialName("daily_chance_of_snow")
    val chanceOfSnow: Int = 0,
    @SerialName("condition")
    val condition: WeatherCondition,
    @SerialName("uv")
    val uvIndex: Float = 0f
)

@Serializable
data class AstroData(
    @SerialName("sunrise")
    val sunrise: String = "",
    @SerialName("sunset")
    val sunset: String = "",
    @SerialName("moonrise")
    val moonrise: String = "",
    @SerialName("moonset")
    val moonset: String = ""
)

@Serializable
data class HourlyWeather(
    @SerialName("time_epoch")
    val timeEpoch: Long = 0,
    @SerialName("time")
    val time: String = "",
    @SerialName("temp_c")
    val temperature: Float = 0f,
    @SerialName("temp_f")
    val temperatureF: Float = 0f,
    @SerialName("is_day")
    val isDay: Int = 0,
    @SerialName("condition")
    val condition: WeatherCondition,
    @SerialName("wind_kph")
    val windKph: Float = 0f,
    @SerialName("wind_mph")
    val windMph: Float = 0f,
    @SerialName("wind_degree")
    val windDegree: Float = 0f,
    @SerialName("wind_dir")
    val windDir: String = "",
    @SerialName("pressure_mb")
    val pressureMb: Float = 0f,
    @SerialName("pressure_in")
    val pressureIn: Float = 0f,
    @SerialName("precip_mm")
    val precipMm: Float = 0f,
    @SerialName("precip_in")
    val precipIn: Float = 0f,
    @SerialName("precip_probability")
    val precipitationProbability: Float = 0f,
    @SerialName("humidity")
    val humidity: Int = 0,
    @SerialName("cloud")
    val cloudiness: Int = 0,
    @SerialName("feelslike_c")
    val feelsLike: Float = 0f,
    @SerialName("feelslike_f")
    val feelsLikeF: Float = 0f,
    @SerialName("windchill_c")
    val windchillC: Float = 0f,
    @SerialName("windchill_f")
    val windchillF: Float = 0f,
    @SerialName("heatindex_c")
    val heatindexC: Float = 0f,
    @SerialName("heatindex_f")
    val heatindexF: Float = 0f,
    @SerialName("dewpoint_c")
    val dewpointC: Float = 0f,
    @SerialName("dewpoint_f")
    val dewpointF: Float = 0f,
    @SerialName("vis_km")
    val visibilityKm: Float = 0f,
    @SerialName("vis_miles")
    val visibilityMiles: Float = 0f,
    @SerialName("gust_kph")
    val gustKph: Float = 0f,
    @SerialName("gust_mph")
    val gustMph: Float = 0f,
    @SerialName("uv")
    val uvIndex: Float = 0f
)

// Legacy domain models (keep for compatibility)
@Serializable
data class Location(
    @SerialName("lat")
    val latitude: Double,
    @SerialName("lon")
    val longitude: Double,
    @SerialName("name")
    val name: String? = null,
    @SerialName("country")
    val country: String? = null,
    @SerialName("state")
    val state: String? = null
)

// Legacy Temperature model for daily forecast
@Serializable
data class Temperature(
    @SerialName("day")
    val day: Float,
    @SerialName("night")
    val night: Float,
    @SerialName("min")
    val min: Float,
    @SerialName("max")
    val max: Float
)

// Legacy DailyWeather model
@Serializable
data class DailyWeather(
    @SerialName("dt")
    val timestamp: Long,
    @SerialName("temp")
    val temperature: Temperature,
    @SerialName("humidity")
    val humidity: Int,
    @SerialName("pressure")
    val pressure: Int,
    @SerialName("wind_speed")
    val windSpeed: Float,
    @SerialName("pop")
    val precipitationProbability: Float,
    @SerialName("weather")
    val weather: List<WeatherDescription>,
    @SerialName("uvi")
    val uvIndex: Float
)

@Serializable
data class WeatherDescription(
    @SerialName("id")
    val id: Int,
    @SerialName("main")
    val main: String,
    @SerialName("description")
    val description: String,
    @SerialName("icon")
    val icon: String
)

