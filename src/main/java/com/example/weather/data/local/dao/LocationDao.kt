package com.example.weather.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.weather.data.local.entity.SavedLocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM saved_locations")
    fun getAllLocations(): Flow<List<SavedLocationEntity>>

    @Query("SELECT * FROM saved_locations WHERE isDefault = 1 LIMIT 1")
    fun getDefaultLocationFlow(): Flow<SavedLocationEntity?>

    @Query("SELECT * FROM saved_locations WHERE locationKey = :locationKey")
    suspend fun getLocation(locationKey: String): SavedLocationEntity?

    @Insert
    suspend fun insertLocation(location: SavedLocationEntity)

    @Update
    suspend fun updateLocation(location: SavedLocationEntity)

    @Delete
    suspend fun deleteLocation(location: SavedLocationEntity)

    @Query("UPDATE saved_locations SET isDefault = 0 WHERE isDefault = 1")
    suspend fun clearDefaultLocation()

    @Query("UPDATE saved_locations SET isDefault = 1 WHERE locationKey = :locationKey")
    suspend fun setAsDefault(locationKey: String)
}

