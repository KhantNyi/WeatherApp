package com.antifragile.weather.util

import android.widget.ImageView
import coil.load
import com.antifragile.weather.R
import com.antifragile.weather.data.repository.WeatherRepository

object WeatherIconHelper {
    
    fun loadWeatherIcon(imageView: ImageView, weatherCode: Int, isDay: Boolean) {
        val iconUrl = WeatherRepository.getWeatherIcon(weatherCode, isDay)
        imageView.load(iconUrl) {
            placeholder(R.drawable.ic_weather_placeholder)
            error(R.drawable.ic_weather_placeholder)
            crossfade(true)
        }
    }
    
    // Get weather-themed background gradient based on weather and time
    fun getBackgroundResource(weatherCode: Int, isDay: Boolean): Int {
        return if (isDay) {
            R.drawable.bg_gradient_day
        } else {
            R.drawable.bg_gradient_night
        }
    }
}
