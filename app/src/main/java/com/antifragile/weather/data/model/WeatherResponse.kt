package com.antifragile.weather.data.model

import com.google.gson.annotations.SerializedName

/**
 * Weather API Response from Open-Meteo
 */
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    @SerializedName("current")
    val current: CurrentWeather?,
    @SerializedName("hourly")
    val hourly: HourlyWeather?,
    @SerializedName("daily")
    val daily: DailyWeather?
)

data class CurrentWeather(
    val time: String,
    @SerializedName("temperature_2m")
    val temperature: Double,
    @SerializedName("relative_humidity_2m")
    val humidity: Int,
    @SerializedName("apparent_temperature")
    val apparentTemperature: Double,
    @SerializedName("is_day")
    val isDay: Int,
    @SerializedName("precipitation")
    val precipitation: Double,
    @SerializedName("weather_code")
    val weatherCode: Int,
    @SerializedName("wind_speed_10m")
    val windSpeed: Double,
    @SerializedName("wind_direction_10m")
    val windDirection: Int
)

data class HourlyWeather(
    val time: List<String>,
    @SerializedName("temperature_2m")
    val temperature: List<Double>,
    @SerializedName("weather_code")
    val weatherCode: List<Int>,
    @SerializedName("is_day")
    val isDay: List<Int>
)

data class DailyWeather(
    val time: List<String>,
    @SerializedName("weather_code")
    val weatherCode: List<Int>,
    @SerializedName("temperature_2m_max")
    val temperatureMax: List<Double>,
    @SerializedName("temperature_2m_min")
    val temperatureMin: List<Double>,
    @SerializedName("sunrise")
    val sunrise: List<String>,
    @SerializedName("sunset")
    val sunset: List<String>,
    @SerializedName("precipitation_sum")
    val precipitationSum: List<Double>,
    @SerializedName("precipitation_probability_max")
    val precipitationProbability: List<Int>?
)

/**
 * Geocoding API Response from Open-Meteo
 */
data class GeocodingResponse(
    val results: List<GeocodingResult>?
)

data class GeocodingResult(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    @SerializedName("country_code")
    val countryCode: String?,
    val admin1: String?, // State/Province
    val timezone: String?
)
