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
            val dayNight = if (isDay) "d" else "n"
            val iconId = when (code) {
                0 -> "01$dayNight"         // Clear sky
                1 -> "02$dayNight"         // Mainly clear
                2 -> "03$dayNight"         // Partly cloudy
                3 -> "04$dayNight"         // Overcast
                45, 48 -> "50$dayNight"    // Fog
                51, 53, 55 -> "09$dayNight" // Drizzle
                56, 57 -> "13$dayNight"    // Freezing drizzle
                61, 63, 65 -> "10$dayNight" // Rain
                66, 67 -> "13$dayNight"    // Freezing rain
                71, 73, 75 -> "13$dayNight" // Snow
                77 -> "13$dayNight"        // Snow grains
                80, 81, 82 -> "09$dayNight" // Rain showers
                85, 86 -> "13$dayNight"    // Snow showers
                95 -> "11$dayNight"        // Thunderstorm
                96, 99 -> "11$dayNight"    // Thunderstorm with hail
                else -> "01$dayNight"
            }
            return "https://openweathermap.org/img/wn/$iconId@2x.png"
        }
    }
}
