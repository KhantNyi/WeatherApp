package com.antifragile.weather.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antifragile.weather.WeatherApp
import com.antifragile.weather.data.model.CityWeather
import com.antifragile.weather.data.model.GeocodingResult
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    
    private val repository by lazy { WeatherApp.instance.repository }
    
    private val _weatherState = MutableLiveData<WeatherState>()
    val weatherState: LiveData<WeatherState> = _weatherState
    
    private val _searchResults = MutableLiveData<List<GeocodingResult>>()
    val searchResults: LiveData<List<GeocodingResult>> = _searchResults
    
    private var currentCityName: String = "Current Location"
    private var currentCountry: String? = null
    private var currentAdmin1: String? = null
    
    fun loadWeatherForLocation(latitude: Double, longitude: Double, cityName: String = "Current Location", country: String? = null, admin1: String? = null) {
        _weatherState.value = WeatherState.Loading
        currentCityName = cityName
        currentCountry = country
        currentAdmin1 = admin1
        
        viewModelScope.launch {
            val result = repository.getWeatherForLocation(
                latitude = latitude,
                longitude = longitude,
                cityName = cityName,
                country = country,
                admin1 = admin1
            )
            
            result.onSuccess { weather ->
                _weatherState.value = WeatherState.Success(weather)
            }.onFailure { error ->
                _weatherState.value = WeatherState.Error(error.message ?: "Unknown error")
            }
        }
    }
    
    fun searchCities(query: String) {
        if (query.length < 2) {
            _searchResults.value = emptyList()
            return
        }
        
        viewModelScope.launch {
            val result = repository.searchCities(query)
            result.onSuccess { cities ->
                _searchResults.value = cities
            }.onFailure {
                _searchResults.value = emptyList()
            }
        }
    }
    
    fun clearSearch() {
        _searchResults.value = emptyList()
    }
    
    sealed class WeatherState {
        object Loading : WeatherState()
        data class Success(val weather: CityWeather) : WeatherState()
        data class Error(val message: String) : WeatherState()
    }
}
