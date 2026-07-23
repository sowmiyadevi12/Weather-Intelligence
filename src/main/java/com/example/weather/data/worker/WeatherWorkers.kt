package com.example.weather.data.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.weather.data.local.WeatherDatabase
import com.example.weather.data.remote.WeatherApiService
import com.example.weather.data.repository.WeatherRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Worker for periodic weather synchronization.
 * Scheduled every 30 minutes — refreshes cached weather for all saved locations.
 */
class WeatherSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val repository = buildRepository()
            repository.cleanupExpiredCache()

            // Refresh weather for every saved location
            val locations = repository.getAllSavedLocations().first()
            locations.forEach { location ->
                repository.refreshWeather(location.latitude, location.longitude, location.name)
            }

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < MAX_RETRY_ATTEMPTS) {
                Result.retry()
            } else {
                applicationContext.sendNotification(
                    channelId = WEATHER_SYNC_CHANNEL_ID,
                    channelName = "Weather Sync",
                    importance = NotificationManager.IMPORTANCE_LOW,
                    notifId = SYNC_NOTIFICATION_ID,
                    title = "Weather Sync Failed",
                    message = "Unable to refresh weather data. Will retry later.",
                    priority = NotificationCompat.PRIORITY_LOW
                )
                Result.failure()
            }
        }
    }

    companion object {
        const val WEATHER_SYNC_CHANNEL_ID  = "weather_sync_channel"
        const val SYNC_NOTIFICATION_ID     = 100
        const val MAX_RETRY_ATTEMPTS       = 3
        const val WORK_NAME                = "WeatherSyncWorker"
    }
}

/**
 * Worker for checking weather alerts and sending push notifications.
 * Runs after each sync — notifies the user about HIGH-severity unread alerts.
 */
class WeatherAlertWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val repository = buildRepository()

            val locations = repository.getAllSavedLocations().first()
            locations.forEach { location ->
                val locationKey = "${location.latitude},${location.longitude}"
                val alerts = repository.getWeatherAlerts(locationKey).first()
                alerts
                    .filter { !it.isRead && it.severity == "HIGH" }
                    .forEach { alert ->
                        applicationContext.sendNotification(
                            channelId = WEATHER_ALERT_CHANNEL_ID,
                            channelName = "Weather Alerts",
                            importance = NotificationManager.IMPORTANCE_HIGH,
                            notifId = ALERT_NOTIFICATION_ID + alert.id,
                            title = "⚠️ ${alert.alertType.replace("_", " ")} — ${location.name}",
                            message = alert.message,
                            priority = NotificationCompat.PRIORITY_HIGH
                        )
                    }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val WEATHER_ALERT_CHANNEL_ID = "weather_alert_channel"
        const val ALERT_NOTIFICATION_ID    = 200
        const val WORK_NAME                = "WeatherAlertWorker"
    }
}

// ── shared helpers ────────────────────────────────────────────────────────────

private fun CoroutineWorker.buildRepository(): WeatherRepositoryImpl {
    val database = WeatherDatabase.getDatabase(applicationContext)
    val json = Json { ignoreUnknownKeys = true; isLenient = true }
    val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    val api = Retrofit.Builder()
        .baseUrl("https://api.weatherapi.com/v1/")
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(WeatherApiService::class.java)
    return WeatherRepositoryImpl(
        context = applicationContext,
        weatherApiService = api,
        weatherDao = database.weatherDao(),
        alertDao = database.alertDao(),
        locationDao = database.locationDao()
    )
}

internal fun Context.sendNotification(
    channelId: String,
    channelName: String,
    importance: Int,
    notifId: Int,
    title: String,
    message: String,
    priority: Int
) {
    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        nm.createNotificationChannel(NotificationChannel(channelId, channelName, importance))
    }
    val notification = NotificationCompat.Builder(this, channelId)
        .setContentTitle(title)
        .setContentText(message)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setPriority(priority)
        .setAutoCancel(true)
        .build()
    nm.notify(notifId, notification)
}
