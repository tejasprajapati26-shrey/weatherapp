package com.weather.app.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "forecast")
data class ForecastEntity(
    @PrimaryKey val uId: String,
    val cityName: String,
    val date: String,
    val mUrl: String,
    val temperature: Double,
    val humidity: String,
    val description: String
)