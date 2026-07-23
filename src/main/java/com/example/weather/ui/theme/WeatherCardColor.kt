package com.example.weather.ui.theme

import androidx.compose.ui.graphics.Color

fun weatherCardColor(condition: String): Color {
    val lower = condition.lowercase()
    return when {
        lower.contains("rain") || lower.contains("drizzle") || lower.contains("shower") -> WeatherCardRain
        lower.contains("snow") || lower.contains("sleet") || lower.contains("blizzard") -> WeatherCardSnow
        lower.contains("thunder") || lower.contains("storm") -> WeatherCardThunder
        lower.contains("mist") || lower.contains("fog") || lower.contains("haze") ||
        lower.contains("smoke") || lower.contains("dust") || lower.contains("sand") -> WeatherCardMist
        lower.contains("hot") || lower.contains("clear") || lower.contains("sunny") -> WeatherCardClear
        lower.contains("cloud") || lower.contains("overcast") -> WeatherCardCloudy
        lower.contains("wind") -> WeatherCardWind
        else -> WeatherCardDefault
    }
}

/**
 * Returns a top→bottom gradient pair for the screen background and top bar,
 * driven by the current weather condition.
 */
fun weatherEmoji(condition: String): String {
    val lower = condition.lowercase()
    return when {
        lower.contains("thunder") || lower.contains("storm") -> "⛈️"
        lower.contains("drizzle")                            -> "🌦️"
        lower.contains("rain") || lower.contains("shower")  -> "🌧️"
        lower.contains("snow") || lower.contains("blizzard")-> "❄️"
        lower.contains("sleet")                             -> "🌨️"
        lower.contains("mist") || lower.contains("fog")     -> "🌫️"
        lower.contains("haze") || lower.contains("smoke")   -> "🌁"
        lower.contains("dust") || lower.contains("sand")    -> "🌪️"
        lower.contains("hot")                               -> "🌡️"
        lower.contains("clear") || lower.contains("sunny")  -> "☀️"
        lower.contains("partly") || lower.contains("few clouds") -> "⛅"
        lower.contains("cloud") || lower.contains("overcast")-> "☁️"
        lower.contains("wind")                              -> "💨"
        else                                                -> "🌤️"
    }
}

/**
 * Returns true when the gradient background is dark enough that white text/cards look good.
 * Returns false for light backgrounds (mist, snow, overcast, wind) where dark tones are needed.
 */
fun weatherIsLightBackground(condition: String): Boolean {
    val lower = condition.lowercase()
    return lower.contains("mist") || lower.contains("fog") || lower.contains("haze") ||
           lower.contains("smoke") || lower.contains("dust") || lower.contains("sand") ||
           lower.contains("snow") || lower.contains("sleet") || lower.contains("blizzard") ||
           lower.contains("cloud") || lower.contains("overcast") || lower.contains("wind")
}

fun weatherGradientColors(condition: String): Pair<Color, Color> {
    val lower = condition.lowercase()
    return when {
        lower.contains("rain") || lower.contains("drizzle") || lower.contains("shower") ->
            Color(0xFF1565C0) to Color(0xFF90CAF9)          // deep blue → light blue
        lower.contains("snow") || lower.contains("sleet") || lower.contains("blizzard") ->
            Color(0xFF90A4AE) to Color(0xFFE3F2FD)          // steel blue → icy white
        lower.contains("thunder") || lower.contains("storm") ->
            Color(0xFF37474F) to Color(0xFF7E57C2)          // dark slate → purple
        lower.contains("mist") || lower.contains("fog") || lower.contains("haze") ||
        lower.contains("smoke") || lower.contains("dust") || lower.contains("sand") ->
            Color(0xFF78909C) to Color(0xFFCFD8DC)          // grey-blue → light grey
        lower.contains("hot") ->
            Color(0xFFBF360C) to Color(0xFFFFCDD2)          // deep red → light red
        lower.contains("clear") || lower.contains("sunny") ->
            Color(0xFF0277BD) to Color(0xFFFFF176)          // sky blue → golden yellow
        lower.contains("cloud") || lower.contains("overcast") ->
            Color(0xFF546E7A) to Color(0xFFECEFF1)          // slate → light grey-blue
        lower.contains("wind") ->
            Color(0xFF2E7D32) to Color(0xFFDCEDC8)          // forest green → light green
        else ->
            Color(0xFF0288D1) to Color(0xFFFFF9C4)          // default sky blue → pale yellow
    }
}

