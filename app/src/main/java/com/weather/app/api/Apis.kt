package com.weather.app.api

import com.weather.app.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface Apis {

    @GET("forecast.json")
    suspend fun getWeatherByCity(
        @Query("q") city: String,
        @Query("key") apiKey: String,
        @Query("days") days: Int = 3
    ): WeatherResponse
}