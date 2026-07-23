package com.example.weather.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.weather.data.local.entity.WeatherAlertEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertDao {
    @Query("SELECT * FROM weather_alerts WHERE locationKey = :locationKey ORDER BY timestamp DESC")
    fun getAlerts(locationKey: String): Flow<List<WeatherAlertEntity>>

    @Insert
    suspend fun insertAlert(alert: WeatherAlertEntity)

    @Update
    suspend fun updateAlert(alert: WeatherAlertEntity)

    @Delete
    suspend fun deleteAlert(alert: WeatherAlertEntity)

    @Query("DELETE FROM weather_alerts WHERE timestamp < :cutoffTime")
    suspend fun deleteOldAlerts(cutoffTime: Long)

    @Query("UPDATE weather_alerts SET isRead = 1 WHERE id = :alertId")
    suspend fun markAsRead(alertId: Int)

    @Query("DELETE FROM weather_alerts WHERE locationKey = :locationKey AND alertType = :alertType AND timestamp > :since")
    suspend fun deleteRecentAlertsByType(locationKey: String, alertType: String, since: Long)

    @Query("SELECT COUNT(*) FROM weather_alerts WHERE locationKey = :locationKey AND alertType = :alertType AND timestamp > :since")
    suspend fun countRecentAlerts(locationKey: String, alertType: String, since: Long): Int
}
