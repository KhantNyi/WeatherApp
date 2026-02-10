package com.antifragile.weather.util

import android.widget.ImageView
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.antifragile.weather.R
import com.antifragile.weather.data.repository.WeatherRepository

object WeatherIconHelper {
    
    private var svgImageLoader: ImageLoader? = null
    
    fun getSvgImageLoader(context: android.content.Context): ImageLoader {
        if (svgImageLoader == null) {
            svgImageLoader = ImageLoader.Builder(context)
                .components {
                    add(SvgDecoder.Factory())
                }
                .build()
        }
        return svgImageLoader!!
    }
    
    fun loadWeatherIcon(imageView: ImageView, weatherCode: Int, isDay: Boolean) {
        val iconUrl = WeatherRepository.getWeatherIcon(weatherCode, isDay)
        val context = imageView.context
        
        val request = ImageRequest.Builder(context)
            .data(iconUrl)
            .target(imageView)
            .placeholder(R.drawable.ic_weather_placeholder)
            .error(R.drawable.ic_weather_placeholder)
            .build()
        
        getSvgImageLoader(context).enqueue(request)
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
