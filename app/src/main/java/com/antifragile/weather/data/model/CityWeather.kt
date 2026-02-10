package com.antifragile.weather.data.model

/**
 * Represents weather data combined with city information
 * Used for display in the UI
 */
data class CityWeather(
    val cityName: String,
    val country: String?,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val apparentTemperature: Double,
    val weatherCode: Int,
    val weatherDescription: String,
    val humidity: Int,
    val windSpeed: Double,
    val isDay: Boolean,
    val highTemp: Double,
    val lowTemp: Double,
    val hourlyForecast: List<HourlyForecast>,
    val dailyForecast: List<DailyForecast>
)

data class HourlyForecast(
    val time: String,
    val displayTime: String,
    val temperature: Double,
    val weatherCode: Int,
    val isDay: Boolean
)

data class DailyForecast(
    val date: String,
    val displayDay: String,
    val weatherCode: Int,
    val highTemp: Double,
    val lowTemp: Double,
    val precipitationProbability: Int
)
