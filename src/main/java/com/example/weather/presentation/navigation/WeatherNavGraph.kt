package com.example.weather.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weather.presentation.screen.AlertsScreen
import com.example.weather.presentation.screen.CurrentWeatherScreen
import com.example.weather.presentation.screen.HourlyForecastScreen
import com.example.weather.presentation.screen.WeeklyForecastScreen
import com.example.weather.presentation.viewmodel.AlertViewModel
import com.example.weather.presentation.viewmodel.WeatherViewModel

sealed class Screen(val route: String) {
    object Current : Screen("current")
    object Hourly  : Screen("hourly")
    object Weekly  : Screen("weekly")
    object Alerts  : Screen("alerts")
}

@Composable
fun WeatherNavGraph(
    latitude: Double,
    longitude: Double,
    locationName: String,
    viewModel: WeatherViewModel,
    alertViewModel: AlertViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Screen.Current.route) {

        composable(Screen.Current.route) {
            CurrentWeatherScreen(
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                viewModel = viewModel,
                alertViewModel = alertViewModel,
                onHourlyClick = { navController.navigate(Screen.Hourly.route) },
                onWeeklyClick = { navController.navigate(Screen.Weekly.route) },
                onAlertsClick = { navController.navigate(Screen.Alerts.route) }
            )
        }

        composable(Screen.Hourly.route) {
            val uiState = viewModel.uiState.collectAsState()
            val weather = uiState.value.weather
            if (weather != null) {
                HourlyForecastScreen(
                    weather = weather,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Weekly.route) {
            val uiState = viewModel.uiState.collectAsState()
            val weather = uiState.value.weather
            if (weather != null) {
                WeeklyForecastScreen(
                    weather = weather,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Alerts.route) {
            val locationKey = "$latitude,$longitude"
            AlertsScreen(
                locationKey = locationKey,
                viewModel = alertViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
