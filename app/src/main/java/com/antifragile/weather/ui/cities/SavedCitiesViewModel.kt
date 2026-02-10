package com.antifragile.weather.ui.cities

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antifragile.weather.WeatherApp
import com.antifragile.weather.data.model.CityWeather
import com.antifragile.weather.data.model.SavedCity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SavedCitiesViewModel : ViewModel() {
    
    private val repository by lazy { WeatherApp.instance.repository }
    
    private val _citiesWithWeather = MutableLiveData<List<Pair<SavedCity, CityWeather?>>>()
    val citiesWithWeather: LiveData<List<Pair<SavedCity, CityWeather?>>> = _citiesWithWeather
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    init {
        loadCities()
    }
    
    fun loadCities() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getSavedCities().collectLatest { cities ->
                // Create pairs with null weather first
                val pairs = cities.map { it to null as CityWeather? }.toMutableList()
                _citiesWithWeather.value = pairs
                
                // Then load weather for each city
                cities.forEachIndexed { index, city ->
                    val result = repository.getWeatherForLocation(
                        latitude = city.latitude,
                        longitude = city.longitude,
                        cityName = city.name,
                        country = city.country,
                        admin1 = city.admin1
                    )
                    result.onSuccess { weather ->
                        pairs[index] = city to weather
                        _citiesWithWeather.value = pairs.toList()
                    }
                }
                _isLoading.value = false
            }
        }
    }
    
    fun deleteCity(city: SavedCity) {
        viewModelScope.launch {
            repository.deleteCity(city)
        }
    }
}
