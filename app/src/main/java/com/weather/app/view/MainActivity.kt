package com.weather.app.view

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.weather.app.api.ApiInstance
import com.weather.app.repository.MainRepository
import com.weather.app.room.AppDatabase
import com.weather.app.ui.theme.WeatherAppTheme
import com.weather.app.viewmodel.HomeViewModel
import com.weather.app.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getInstance(applicationContext)
        val repository = MainRepository( db.forecastDao())
        val viewModel: HomeViewModel by viewModels {
            MainViewModelFactory(repository)
        }
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                HomeScreen(LocalContext.current, viewModel)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WeatherAppTheme {
        //HomeScreen(LocalContext.current, viewModel)
    }
}