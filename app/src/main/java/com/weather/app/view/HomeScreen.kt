package com.weather.app.view

import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.weather.app.model.Condition
import com.weather.app.model.Day
import com.weather.app.model.ForecastDay
import com.weather.app.utils.Utility
import com.weather.app.viewmodel.HomeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(mContext: Context, viewModel: HomeViewModel) {

    val mForeCastList by viewModel.forecast.collectAsState()
    val mLocalForeCastList by viewModel.forecastFromLocal.collectAsState()
    var mEnterCity by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    Box (modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(2.dp)){
        /*Main View*/
        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight().padding(20.dp)) {
            Text("3 Day Broadcast Detail", modifier = Modifier.fillMaxWidth().padding(10.dp), fontSize = 24.sp,
                textAlign = TextAlign.Center)
            /*Top Search View*/
            Row (modifier = Modifier.fillMaxWidth().height(80.dp).padding(10.dp), verticalAlignment = Alignment.CenterVertically){
                /*Edit Text Field*/
                OutlinedTextField(
                    modifier = Modifier.weight(1F),
                    value = mEnterCity,
                    onValueChange = {
                        mEnterCity = it
                    },
                    label = { Text("Enter city", color = Color.Blue)},
                    textStyle = TextStyle(color = Color.Black), // Input text color
                    singleLine = true,
                )

                /*Space*/
                Spacer(modifier = Modifier.width(5.dp))

                /* Button Field*/
                FilledButtonExample(mContext, mEnterCity.trimEnd(), viewModel)
            }

            val mOnlineStatus = if (Utility.isInternetAvailable(mContext)){
                "Online"
            }else{
                "Offline"
            }

            Text(mOnlineStatus, modifier = Modifier.fillMaxWidth().padding(10.dp), fontSize = 18.sp,
                textAlign = TextAlign.Center)

            /* List view data*/
            if (Utility.isInternetAvailable(mContext)){
                LazyColumn {
                    items(mForeCastList){
                            it ->
                        WeatherCardItem(it)
                    }
                }
            }else{
                if (Utility.isInternetAvailable(mContext) && mLocalForeCastList.isEmpty()){
                    Toast.makeText(mContext, "Weather data not found", Toast.LENGTH_SHORT).show()
                }
                LazyColumn {
                    items(mLocalForeCastList){
                            it ->
                        val mIt = ForecastDay(it.date, Day(0.0, 0.0, it.temperature, Condition(it.humidity, it.mUrl)))
                        WeatherCardItem(mIt)
                    }
                }
            }



        }

        /*Loading Progress*/
        ProgressDialog(isLoading)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherCardItem(it: ForecastDay) {
    Card (modifier = Modifier.padding(5.dp)) {
        Column {
            Text(Utility.getDayName(it.date.toString()),
                modifier = Modifier.fillMaxWidth().padding(8.dp), fontSize = 20.sp,
                textAlign = TextAlign.Start)

            Row (modifier = Modifier.padding(5.dp)) {
                AsyncImage(modifier = Modifier.height(60.dp).width(60.dp),
                    contentDescription = "", model = "https:${it.day.condition.icon}",
                    contentScale = ContentScale.FillBounds)

                Column (modifier = Modifier.weight(1F)) {
                    Text(it.day.avgtemp_c.toString()+"°C",
                        modifier = Modifier.fillMaxWidth().padding(2.dp), fontSize = 24.sp,
                        textAlign = TextAlign.Start)

                    Text(it.day.condition.text,
                        modifier = Modifier.fillMaxWidth().padding(2.dp), fontSize = 16.sp,
                        textAlign = TextAlign.Start)
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FilledButtonExample(mContext: Context, mEnterCity: String, viewModel: HomeViewModel) {
    Button(onClick = {
        if (mEnterCity.isEmpty()){
            Toast.makeText(mContext, "Enter your city", Toast.LENGTH_LONG).show()
        }else{
            //Toast.makeText(mContext, "You click on button $mEnterCity", Toast.LENGTH_LONG).show()
            if (Utility.isInternetAvailable(mContext)){
                viewModel.clearWeatherList()
                viewModel.fetchWeather(mEnterCity, "9e30a5a3d56049b1831191048252309")
            }else{
               //Fetch Data from local data base
                viewModel.clearLocalWeatherList()
                viewModel.fetchDataFromRoom(mEnterCity, Utility.getCurrentData())
            }
        }
    }) {
        Text("Find")
    }
}

@Composable
fun ProgressDialog(show : Boolean){
    if (show) {
        Dialog(onDismissRequest = {}) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
            ) {
                CircularProgressIndicator()
            }
        }
    }
}