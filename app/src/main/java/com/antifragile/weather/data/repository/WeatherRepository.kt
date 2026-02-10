package com.antifragile.weather.data.repository

import com.antifragile.weather.data.api.GeocodingApiService
import com.antifragile.weather.data.api.RetrofitClient
import com.antifragile.weather.data.api.WeatherApiService
import com.antifragile.weather.data.db.CityDao
import com.antifragile.weather.data.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

class WeatherRepository(
    private val cityDao: CityDao,
    private val weatherApi: WeatherApiService = RetrofitClient.weatherApiService,
    private val geocodingApi: GeocodingApiService = RetrofitClient.geocodingApiService
) {
    
    // Saved Cities
    fun getSavedCities(): Flow<List<SavedCity>> = cityDao.getAllCities()
    
    suspend fun getSavedCitiesList(): List<SavedCity> = cityDao.getAllCitiesList()
    
    suspend fun saveCity(city: SavedCity): Long = cityDao.insertCity(city)
    
    suspend fun deleteCity(city: SavedCity) = cityDao.deleteCity(city)
    
    suspend fun deleteCityById(id: Long) = cityDao.deleteCityById(id)
    
    suspend fun isCitySaved(lat: Double, lon: Double): Boolean {
        return cityDao.getCityByLocation(lat, lon) != null
    }
    
    // Weather Data
    suspend fun getWeatherForLocation(
        latitude: Double,
        longitude: Double,
        cityName: String,
        country: String? = null,
        admin1: String? = null
    ): Result<CityWeather> {
        return try {
            val response = weatherApi.getWeather(latitude, longitude)
            val cityWeather = mapResponseToCityWeather(response, cityName, country, admin1)
            Result.success(cityWeather)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // City Search
    suspend fun searchCities(query: String): Result<List<GeocodingResult>> {
        return try {
            val response = geocodingApi.searchCities(query)
            Result.success(response.results ?: emptyList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun mapResponseToCityWeather(
        response: WeatherResponse,
        cityName: String,
        country: String?,
        admin1: String?
    ): CityWeather {
        val current = response.current!!
        val daily = response.daily!!
        val hourly = response.hourly
        
        val hourlyForecasts = hourly?.let { h ->
            h.time.take(24).mapIndexed { index, time ->
                val dateTime = LocalDateTime.parse(time, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                HourlyForecast(
                    time = time,
                    displayTime = if (index == 0) "Now" else dateTime.format(DateTimeFormatter.ofPattern("ha")),
                    temperature = h.temperature[index],
                    weatherCode = h.weatherCode[index],
                    isDay = h.isDay[index] == 1
                )
            }
        } ?: emptyList()
        
        val dailyForecasts = daily.time.mapIndexed { index, date ->
            val localDate = java.time.LocalDate.parse(date)
            val dayName = if (index == 0) "Today" else localDate.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            DailyForecast(
                date = date,
                displayDay = dayName,
                weatherCode = daily.weatherCode[index],
                highTemp = daily.temperatureMax[index],
                lowTemp = daily.temperatureMin[index],
                precipitationProbability = daily.precipitationProbability?.getOrNull(index) ?: 0
            )
        }
        
        return CityWeather(
            cityName = cityName,
            country = country,
            admin1 = admin1,
            latitude = response.latitude,
            longitude = response.longitude,
            temperature = current.temperature,
            apparentTemperature = current.apparentTemperature,
            weatherCode = current.weatherCode,
            weatherDescription = getWeatherDescription(current.weatherCode),
            humidity = current.humidity,
            windSpeed = current.windSpeed,
            isDay = current.isDay == 1,
            highTemp = daily.temperatureMax.firstOrNull() ?: current.temperature,
            lowTemp = daily.temperatureMin.firstOrNull() ?: current.temperature,
            hourlyForecast = hourlyForecasts,
            dailyForecast = dailyForecasts
        )
    }
    
    companion object {
        fun getWeatherDescription(code: Int): String {
            return when (code) {
                0 -> "Clear sky"
                1 -> "Mainly clear"
                2 -> "Partly cloudy"
                3 -> "Overcast"
                45, 48 -> "Foggy"
                51, 53, 55 -> "Drizzle"
                56, 57 -> "Freezing drizzle"
                61, 63, 65 -> "Rain"
                66, 67 -> "Freezing rain"
                71, 73, 75 -> "Snow"
                77 -> "Snow grains"
                80, 81, 82 -> "Rain showers"
                85, 86 -> "Snow showers"
                95 -> "Thunderstorm"
                96, 99 -> "Thunderstorm with hail"
                else -> "Unknown"
            }
        }
        
        fun getWeatherIcon(code: Int, isDay: Boolean): String {
            val baseUrl = "https://raw.githubusercontent.com/basmilius/weather-icons/dev/production/fill/all/"
            val iconName = when (code) {
                0 -> if (isDay) "clear-day" else "clear-night"
                1 -> if (isDay) "partly-cloudy-day" else "partly-cloudy-night"
                2 -> if (isDay) "partly-cloudy-day" else "partly-cloudy-night"
                3 -> "overcast"
                45, 48 -> "fog"
                51, 53, 55 -> "drizzle"
                56, 57 -> "sleet"
                61, 63, 65 -> "rain"
                66, 67 -> "sleet"
                71, 73, 75 -> "snow"
                77 -> "snow"
                80, 81, 82 -> "rain"
                85, 86 -> "snow"
                95 -> "thunderstorms"
                96, 99 -> "thunderstorms"
                else -> if (isDay) "clear-day" else "clear-night"
            }
            return "$baseUrl$iconName.svg"
        }
    }
}
