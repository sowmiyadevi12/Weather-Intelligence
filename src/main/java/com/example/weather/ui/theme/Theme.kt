package com.example.weather.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = PrimaryDark,
    secondary = Secondary,
    onSecondary = Color.White,
    secondaryContainer = SecondaryLight,
    onSecondaryContainer = SecondaryDark,
    tertiary = SunnyColor,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFFFFF9E6),
    onTertiaryContainer = Color(0xFF684E00),
    error = Error,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Error,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = Color(0xFF616161)
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryLight,
    onPrimary = PrimaryDark,
    primaryContainer = Primary,
    onPrimaryContainer = PrimaryLight,
    secondary = SecondaryLight,
    onSecondary = SecondaryDark,
    secondaryContainer = Secondary,
    onSecondaryContainer = SecondaryLight,
    tertiary = SunnyColor,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF684E00),
    onTertiaryContainer = Color(0xFFFFF9E6),
    error = Error,
    onError = Color.White,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1F1F1F),
    onBackground = Color(0xFFE8E8E8),
    surface = Color(0xFF2A2A2A),
    onSurface = Color(0xFFE8E8E8),
    surfaceVariant = Color(0xFF424242),
    onSurfaceVariant = Color(0xFFB0B0B0)
)

/**
 * Dynamic theme based on weather condition
 */
@Composable
fun getWeatherColorScheme(weatherCondition: String?): ColorScheme {
    return when {
        weatherCondition?.contains("rain", ignoreCase = true) == true -> {
            darkColorScheme(
                primary = RainyColor,
                secondary = CloudyColor,
                background = Color(0xFF37474F),
                surface = Color(0xFF455A64)
            )
        }
        weatherCondition?.contains("cloud", ignoreCase = true) == true -> {
            lightColorScheme(
                primary = CloudyColor,
                secondary = Color(0xFFB0BEC5),
                background = Color(0xFFFAFAFA)
            )
        }
        weatherCondition?.contains("clear", ignoreCase = true) == true || 
        weatherCondition?.contains("sunny", ignoreCase = true) == true -> {
            lightColorScheme(
                primary = SunnyColor,
                secondary = Secondary,
                tertiary = Primary,
                background = Color(0xFFFFF8E1)
            )
        }
        weatherCondition?.contains("storm", ignoreCase = true) == true ||
        weatherCondition?.contains("thunder", ignoreCase = true) == true -> {
            darkColorScheme(
                primary = StormColor,
                secondary = Error,
                background = Color(0xFF0D0D0D)
            )
        }
        isSystemInDarkTheme() -> DarkColorScheme
        else -> LightColorScheme
    }
}

@Composable
fun WeatherTheme(
    weatherCondition: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (weatherCondition != null && weatherCondition.isNotEmpty()) {
        getWeatherColorScheme(weatherCondition)
    } else if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}