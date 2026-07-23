package com.example.weather

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.weather.data.local.WeatherDatabase
import com.example.weather.data.remote.WeatherApiService
import com.example.weather.data.repository.WeatherRepositoryImpl
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.weather.data.worker.WeatherAlertWorker
import com.example.weather.data.worker.WeatherSyncWorker
import com.example.weather.presentation.navigation.WeatherNavGraph
import com.example.weather.presentation.viewmodel.AlertViewModel
import com.example.weather.presentation.viewmodel.WeatherViewModel
import com.example.weather.ui.theme.WeatherTheme
import com.example.weather.util.LocationManager
import com.example.weather.util.NetworkMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private lateinit var locationManager: LocationManager
    private var viewModel: WeatherViewModel? = null
    private var alertViewModel: AlertViewModel? = null
    private val latitude = mutableStateOf(40.7128)
    private val longitude = mutableStateOf(-74.0060)
    private val locationName = mutableStateOf("New York")
    private val isLoadingLocation = mutableStateOf(true)
    private val hasError = mutableStateOf(false)
    private val errorMessage = mutableStateOf("")

    private var connectivityJob: Job? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            getDeviceLocation()
        } else {
            isLoadingLocation.value = false
            if (viewModel != null) {
                loadWeatherData()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        locationManager = LocationManager(this)
        setupViewModel()
        scheduleWorkers()
        requestLocationPermission()

        setContent {
            WeatherApp(
                latitude = latitude.value,
                longitude = longitude.value,
                locationName = locationName.value,
                isLoadingLocation = isLoadingLocation.value,
                viewModel = viewModel,
                alertViewModel = alertViewModel,
                hasError = hasError.value,
                errorMessage = errorMessage.value
            )
        }
    }

    override fun onResume() {
        super.onResume()
        // Start observing connectivity — auto-refresh when internet comes back
        connectivityJob = CoroutineScope(Dispatchers.Main).launch {
            var wasOffline = false
            NetworkMonitor.observeConnectivity(applicationContext).collect { isOnline ->
                if (isOnline && wasOffline && !isLoadingLocation.value) {
                    // Came back online — fetch fresh data immediately
                    loadWeatherData()
                }
                wasOffline = !isOnline
            }
        }
    }

    override fun onPause() {
        super.onPause()
        connectivityJob?.cancel()
        connectivityJob = null
    }

    private fun setupViewModel() {
        try {
            android.util.Log.d("MainActivity", "Starting database initialization...")
            val database = WeatherDatabase.getDatabase(this)
            android.util.Log.d("MainActivity", "Database initialized successfully")
            
            android.util.Log.d("MainActivity", "Starting API service initialization...")
            val json = Json { ignoreUnknownKeys = true; isLenient = true }
            val contentType = "application/json".toMediaType()
            
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()

            val weatherApiService = Retrofit.Builder()
                .baseUrl("https://api.weatherapi.com/v1/")
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory(contentType))
                .build()
                .create(WeatherApiService::class.java)
            android.util.Log.d("MainActivity", "API service initialized successfully")

            android.util.Log.d("MainActivity", "Creating repository...")
            val repository = WeatherRepositoryImpl(
                context = applicationContext,
                weatherApiService = weatherApiService,
                weatherDao = database.weatherDao(),
                alertDao = database.alertDao(),
                locationDao = database.locationDao()
            )
            android.util.Log.d("MainActivity", "Repository created successfully")

            android.util.Log.d("MainActivity", "Creating ViewModel...")
            viewModel = WeatherViewModel(repository)
            alertViewModel = AlertViewModel(repository)
            android.util.Log.d("MainActivity", "ViewModel created successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error in setupViewModel: ${e.message}", e)
            e.printStackTrace()
            hasError.value = true
        }
    }

    private fun requestLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getDeviceLocation()
            }
            else -> {
                requestPermissionLauncher.launch(
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            }
        }
    }

    private fun getDeviceLocation() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val location = locationManager.getCurrentLocation()
                if (location != null) {
                    latitude.value = location.first
                    longitude.value = location.second
                    locationName.value = locationManager.getLocationName(location.first, location.second)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoadingLocation.value = false
                loadWeatherData()
            }
        }
    }

    private fun scheduleWorkers() {
        val workManager = WorkManager.getInstance(applicationContext)
        val networkConstraint = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Sync weather every 30 minutes when network is available
        val syncRequest = PeriodicWorkRequestBuilder<WeatherSyncWorker>(
            30, java.util.concurrent.TimeUnit.MINUTES
        )
            .setConstraints(networkConstraint)
            .build()

        // Check and notify alerts every 30 minutes
        val alertRequest = PeriodicWorkRequestBuilder<WeatherAlertWorker>(
            30, java.util.concurrent.TimeUnit.MINUTES
        )
            .setConstraints(networkConstraint)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WeatherSyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
        workManager.enqueueUniquePeriodicWork(
            WeatherAlertWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            alertRequest
        )
    }

    private fun loadWeatherData() {
        viewModel?.loadWeather(latitude.value, longitude.value, locationName.value)
    }
}

@Composable
fun WeatherApp(
    latitude: Double = 40.7128,
    longitude: Double = -74.0060,
    locationName: String = "New York",
    isLoadingLocation: Boolean = true,
    viewModel: WeatherViewModel? = null,
    alertViewModel: AlertViewModel? = null,
    hasError: Boolean = false,
    errorMessage: String = ""
) {
    WeatherTheme {
        Surface {
            when {
                hasError -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        androidx.compose.material3.Text(
                            "Error:",
                            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        androidx.compose.material3.Text(
                            errorMessage,
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                        )
                    }
                }
                isLoadingLocation || viewModel == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    WeatherNavGraph(
                        latitude = latitude,
                        longitude = longitude,
                        locationName = locationName,
                        viewModel = viewModel,
                        alertViewModel = alertViewModel!!
                    )
                }
            }
        }
    }
}