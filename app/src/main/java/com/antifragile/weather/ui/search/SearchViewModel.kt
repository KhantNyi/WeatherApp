package com.antifragile.weather.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antifragile.weather.WeatherApp
import com.antifragile.weather.data.model.GeocodingResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {
    
    private val repository by lazy { WeatherApp.instance.repository }
    
    private val _searchResults = MutableLiveData<List<GeocodingResult>>()
    val searchResults: LiveData<List<GeocodingResult>> = _searchResults
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private var searchJob: Job? = null
    
    fun search(query: String) {
        searchJob?.cancel()
        
        if (query.length < 2) {
            _searchResults.value = emptyList()
            return
        }
        
        searchJob = viewModelScope.launch {
            _isLoading.value = true
            delay(300) // Debounce
            
            val result = repository.searchCities(query)
            result.onSuccess { cities ->
                _searchResults.value = cities
            }.onFailure {
                _searchResults.value = emptyList()
            }
            
            _isLoading.value = false
        }
    }
    
    fun clearSearch() {
        searchJob?.cancel()
        _searchResults.value = emptyList()
    }
}
