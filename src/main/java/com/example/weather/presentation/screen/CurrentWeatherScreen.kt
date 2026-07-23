package com.example.weather.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.presentation.viewmodel.AlertViewModel
import com.example.weather.presentation.viewmodel.WeatherViewModel
import com.example.weather.ui.theme.WeatherTheme
import com.example.weather.ui.theme.weatherCardColor
import com.example.weather.ui.theme.weatherEmoji
import com.example.weather.ui.theme.weatherGradientColors
import com.example.weather.ui.theme.weatherIsLightBackground
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrentWeatherScreen(
    latitude: Double = 40.7128,
    longitude: Double = -74.0060,
    locationName: String = "New York",
    onHourlyClick: () -> Unit = {},
    onWeeklyClick: () -> Unit = {},
    onAlertsClick: () -> Unit = {},
    viewModel: WeatherViewModel? = null,
    alertViewModel: AlertViewModel? = null
) {
    // Use provided viewModel or create a mock one for preview
    val vm = viewModel ?: WeatherViewModel(MockWeatherRepository())
    val uiState = vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val unreadAlertCount = alertViewModel?.uiState?.collectAsState()?.value?.unreadCount ?: 0

    LaunchedEffect(latitude, longitude) {
        vm.loadWeather(latitude, longitude, locationName)
        alertViewModel?.loadAlertsForLocation("$latitude,$longitude")
    }

    LaunchedEffect(uiState.value.error) {
        uiState.value.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    val weather = uiState.value.weather

    WeatherTheme(weatherCondition = weather?.weatherMain) {
        val condition = weather?.weatherMain ?: ""
        val (gradientTop, gradientBottom) = remember(condition) { weatherGradientColors(condition) }
        val isLight = remember(condition) { weatherIsLightBackground(condition) }
        val gradient = Brush.verticalGradient(listOf(gradientTop, gradientBottom))
        val topBarContainerColor = gradientTop.copy(alpha = 0.95f)
        // On light backgrounds use dark top-bar text; on dark use white
        val topBarContentColor = if (isLight) Color(0xFF1A1A2E) else Color.White
        val onGradientColor = if (isLight) Color(0xFF1A1A2E) else Color.White

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = weatherEmoji(weather?.weatherMain ?: ""),
                                fontSize = 22.sp
                            )
                            Text(
                                text = "Weather Intelligence",
                                color = topBarContentColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    },
                    actions = {
                        // Alert bell with unread badge
                        IconButton(onClick = onAlertsClick) {
                            BadgedBox(
                                badge = {
                                    if (unreadAlertCount > 0) {
                                        Badge { Text(unreadAlertCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, "Alerts", tint = topBarContentColor)
                            }
                        }
                        IconButton(
                            onClick = { vm.refreshWeather(latitude, longitude, locationName) },
                            enabled = !uiState.value.isLoading
                        ) {
                            Icon(Icons.Default.Refresh, "Refresh", tint = topBarContentColor)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarContainerColor,
                        scrolledContainerColor = topBarContainerColor,
                        titleContentColor = topBarContentColor,
                        actionIconContentColor = topBarContentColor
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
            ) {
            when {
                uiState.value.isLoading && weather == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.value.isOfflineNoCache -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "📡",
                                style = MaterialTheme.typography.displayMedium
                            )
                            Text(
                                text = "You are offline",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "No cached data available. Please connect to the internet to load weather data.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                weather != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        // Offline banner
                        if (uiState.value.isOfflineCached) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "📡 Offline — showing cached data",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                        CurrentWeatherContent(
                            weather = weather,
                            locationName = locationName,
                            onGradientColor = onGradientColor,
                            isRefreshing = uiState.value.isLoading,
                            onHourlyClick = onHourlyClick,
                            onWeeklyClick = onWeeklyClick,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Failed to load weather data")
                    }
                }
            }           // closes when
        }               // closes Box (gradient background)
        }               // closes Scaffold { paddingValues -> }
    }                   // closes WeatherTheme
}


@Composable
private fun CurrentWeatherContent(
    weather: CachedWeatherEntity,
    locationName: String,
    onGradientColor: Color,
    isRefreshing: Boolean,
    onHourlyClick: () -> Unit = {},
    onWeeklyClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Current location label
        Text(
            text = "📍 Current Location",
            style = MaterialTheme.typography.labelMedium,
            color = onGradientColor.copy(alpha = 0.7f)
        )
        Text(
            text = locationName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = onGradientColor
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Main temperature card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = weatherCardColor(weather.weatherMain)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = weather.weatherMain,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "${weather.temperature.roundToInt()}°C",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Feels like ${weather.feelsLike.roundToInt()}°C",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Weather details grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeatherDetailCard(
                title = "Humidity",
                value = "${weather.humidity}%",
                modifier = Modifier.weight(1f)
            )
            WeatherDetailCard(
                title = "Pressure",
                value = "${weather.pressure} hPa",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeatherDetailCard(
                title = "Wind Speed",
                value = "${weather.windSpeed.roundToInt()} m/s",
                modifier = Modifier.weight(1f)
            )
            WeatherDetailCard(
                title = "Visibility",
                value = "${weather.visibility / 1000}km",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeatherDetailCard(
                title = "Cloud Cover",
                value = "${weather.cloudiness}%",
                modifier = Modifier.weight(1f)
            )
            WeatherDetailCard(
                title = "UV Index",
                value = "${weather.uvIndex.roundToInt()}",
                icon = Icons.Default.Warning,
                modifier = Modifier.weight(1f)
            )
        }

        if (isRefreshing) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Forecast navigation cards ──────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ForecastNavCard(
                emoji = "⏱",
                label = "Hourly Forecast",
                sublabel = "Today · 24-hour breakdown",
                contentColor = onGradientColor,
                onClick = onHourlyClick,
                modifier = Modifier.fillMaxWidth()
            )
            ForecastNavCard(
                emoji = "📅",
                label = "7-Day Forecast",
                sublabel = "Weekly outlook",
                contentColor = onGradientColor,
                onClick = onWeeklyClick,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ForecastNavCard(
    emoji: String,
    label: String,
    sublabel: String,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // On light gradients use a dark-tinted card overlay; on dark use white overlay
    val isLight = contentColor != Color.White
    val cardOverlay = if (isLight) contentColor.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.18f)
    val iconBoxColor = if (isLight) contentColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.25f)

    Card(
        modifier = modifier.clickable { onClick() },
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = cardOverlay),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(color = iconBoxColor, shape = MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 22.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    Text(
                        text = sublabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor.copy(alpha = 0.65f)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.65f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun WeatherDetailCard(
    title: String,
    value: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Mock repository for preview/standalone use
class MockWeatherRepository : com.example.weather.domain.repository.WeatherRepository {
    override fun getWeatherForLocation(
        latitude: Double,
        longitude: Double,
        locationName: String,
        forceRefresh: Boolean
    ) = kotlinx.coroutines.flow.flowOf(Result.success(mockWeather()))

    override suspend fun refreshWeather(
        latitude: Double,
        longitude: Double,
        locationName: String
    ) = Result.success(mockWeather())

    override fun getAllSavedLocations() = kotlinx.coroutines.flow.flowOf<List<com.example.weather.data.local.entity.SavedLocationEntity>>(emptyList())
    override fun getDefaultLocation() = kotlinx.coroutines.flow.flowOf<com.example.weather.data.local.entity.SavedLocationEntity?>(null)
    override suspend fun saveLocation(latitude: Double, longitude: Double, name: String, setAsDefault: Boolean) {}
    override fun getWeatherAlerts(locationKey: String) = kotlinx.coroutines.flow.flowOf<List<com.example.weather.data.local.entity.WeatherAlertEntity>>(emptyList())
    override suspend fun checkAndCreateAlerts(weather: CachedWeatherEntity) {}
    override suspend fun markAlertAsRead(alert: com.example.weather.data.local.entity.WeatherAlertEntity) {}
    override suspend fun cleanupExpiredCache() {}

    private fun mockWeather() = CachedWeatherEntity(
        locationKey = "40.7128,-74.0060",
        latitude = 40.7128,
        longitude = -74.0060,
        locationName = "New York",
        temperature = 20f,
        feelsLike = 18f,
        humidity = 65,
        pressure = 1013,
        windSpeed = 5f,
        windDegree = 180f,
        cloudiness = 20,
        uvIndex = 5f,
        visibility = 10000,
        weatherMain = "Partly Cloudy",
        weatherDescription = "partly cloudy",
        weatherIcon = "02d",
        dailyForecast = "[]",
        timestamp = System.currentTimeMillis(),
        ttl = 1800000L
    )
}
