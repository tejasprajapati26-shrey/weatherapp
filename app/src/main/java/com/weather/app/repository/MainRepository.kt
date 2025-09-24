package com.weather.app.repository

import com.weather.app.api.ApiInstance
import com.weather.app.model.WeatherResponse
import com.weather.app.room.ForecastDao
import com.weather.app.room.ForecastEntity

class MainRepository(forecastDao: ForecastDao) {
    private val api = ApiInstance.api
    private val mForecastDao = forecastDao

    suspend fun getWeather(city: String, apiKey: String): WeatherResponse {
        return api.getWeatherByCity(city, apiKey)
    }

    suspend fun getWeatherDataFromLocalDB(mCity: String, currentData: String): List<ForecastEntity> {
        return mForecastDao.getForecastForCity(mCity, currentData)
    }

    suspend fun insertToRoom(entities: List<ForecastEntity>) {
        return mForecastDao.insertAll(entities)
    }
}