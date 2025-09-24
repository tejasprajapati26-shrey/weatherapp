package com.weather.app.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ForecastDao {
    @Query("SELECT * FROM forecast WHERE cityName = :city AND date >= :startDate ORDER BY date ASC LIMIT 3")
    suspend fun getForecastForCity(city: String, startDate: String): List<ForecastEntity>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<ForecastEntity>)


    @Query("DELETE FROM forecast WHERE cityName = :city")
    suspend fun deleteForCity(city: String)
}