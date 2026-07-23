package com.example.weather.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.weather.data.local.dao.AlertDao
import com.example.weather.data.local.dao.LocationDao
import com.example.weather.data.local.dao.WeatherDao
import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.data.local.entity.SavedLocationEntity
import com.example.weather.data.local.entity.WeatherAlertEntity

@Database(
    entities = [
        CachedWeatherEntity::class,
        WeatherAlertEntity::class,
        SavedLocationEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
    abstract fun alertDao(): AlertDao
    abstract fun locationDao(): LocationDao

    companion object {
        const val DATABASE_NAME = "weather_db"

        @Volatile
        private var INSTANCE: WeatherDatabase? = null

        fun getDatabase(context: Context): WeatherDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WeatherDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
