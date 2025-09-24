package com.weather.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weather.app.model.ForecastDay
import com.weather.app.repository.MainRepository
import com.weather.app.room.ForecastEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: MainRepository): ViewModel() {
    // Forecast list for 3 days
    private val _forecast = MutableStateFlow<List<ForecastDay>>(emptyList())
    val forecast: StateFlow<List<ForecastDay>> = _forecast

    private var _forecastFromLocal = MutableStateFlow<List<ForecastEntity>>(emptyList())
    val forecastFromLocal: StateFlow<List<ForecastEntity>> = _forecastFromLocal
    private val _isLoading = MutableStateFlow(false)
    private val _isOnline = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    val isOnline: StateFlow<Boolean> = _isOnline

    fun fetchWeather(city: String, apiKey: String) {
        _isOnline.value = true
        viewModelScope.launch {
            try {
                _isLoading.value = true  // start loading
                val response = repository.getWeather(city, apiKey)
                _forecast.value = response.forecast.forecastday
                insertToLocal(_forecast.value, city)
            } catch (e: Exception) {
                e.printStackTrace()
                //_weather.value = null
            }finally {
                _isLoading.value = false  // stop loading
            }
        }
    }

    private suspend fun insertToLocal(forecastList: List<ForecastDay>, mEnterCity: String) {
        val entities = forecastList.map { day ->
            ForecastEntity(
                uId = mEnterCity + " | " + day.date,
                cityName = mEnterCity,
                date = day.date,
                mUrl = day.day.condition.icon,
                temperature = day.day.avgtemp_c,
                humidity = day.day.condition.text,
                description = day.day.condition.text,
            )
        }
        repository.insertToRoom(entities)  // call DAO via repository
    }

    fun clearWeatherList() {
        _forecast.value = emptyList()
    }

    fun clearLocalWeatherList() {
        _forecastFromLocal.value = emptyList()
    }

    fun fetchDataFromRoom(mEnterCity: String, currentData: String) {
        _isOnline.value = false
        viewModelScope.launch {
            try {
                _isLoading.value = true  // start loading
                val response = repository.getWeatherDataFromLocalDB(mEnterCity, currentData)
                _forecastFromLocal.value = response
            } catch (e: Exception) {
                e.printStackTrace()
                //_weather.value = null
            }finally {
                _isLoading.value = false  // stop loading
            }
        }

    }
}