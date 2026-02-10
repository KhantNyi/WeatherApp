package com.antifragile.weather.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antifragile.weather.WeatherApp
import com.antifragile.weather.data.model.CityWeather
import kotlinx.coroutines.launch

class CityDetailViewModel : ViewModel() {
    
    private val repository by lazy { WeatherApp.instance.repository }
    
    private val _weatherState = MutableLiveData<WeatherState>()
    val weatherState: LiveData<WeatherState> = _weatherState
    
    fun loadWeather(
        latitude: Double,
        longitude: Double,
        cityName: String,
        country: String?,
        admin1: String?
    ) {
        _weatherState.value = WeatherState.Loading
        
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
    
    sealed class WeatherState {
        object Loading : WeatherState()
        data class Success(val weather: CityWeather) : WeatherState()
        data class Error(val message: String) : WeatherState()
    }
}
