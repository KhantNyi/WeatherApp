package com.antifragile.weather.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.antifragile.weather.WeatherApp
import com.antifragile.weather.data.model.SavedCity
import com.antifragile.weather.databinding.FragmentCityDetailBinding
import com.antifragile.weather.ui.MainActivity
import com.antifragile.weather.ui.home.DailyAdapter
import com.antifragile.weather.ui.home.HourlyAdapter
import com.antifragile.weather.util.WeatherIconHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CityDetailFragment : Fragment() {
    
    private var _binding: FragmentCityDetailBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: CityDetailViewModel by viewModels()
    
    private val hourlyAdapter = HourlyAdapter()
    private val dailyAdapter = DailyAdapter()
    
    // Arguments from bundle
    private var cityId: Long = -1L
    private var cityName: String = ""
    private var latitude: Float = 0f
    private var longitude: Float = 0f
    private var country: String? = null
    private var admin1: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            cityId = it.getLong("cityId", -1L)
            cityName = it.getString("cityName", "")
            latitude = it.getFloat("latitude", 0f)
            longitude = it.getFloat("longitude", 0f)
            country = it.getString("country")
            admin1 = it.getString("admin1")
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCityDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        setupObservers()
        loadWeather()
    }
    
    private fun setupUI() {
        binding.recyclerHourly.adapter = hourlyAdapter
        binding.recyclerDaily.adapter = dailyAdapter
        
        binding.swipeRefresh.setOnRefreshListener {
            loadWeather()
        }
        
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.btnSave.setOnClickListener {
            saveCity()
        }
    }
    
    private fun setupObservers() {
        viewModel.weatherState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is CityDetailViewModel.WeatherState.Loading -> {
                    binding.swipeRefresh.isRefreshing = true
                    binding.loadingOverlay.visibility = View.VISIBLE
                }
                is CityDetailViewModel.WeatherState.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.loadingOverlay.visibility = View.GONE
                    
                    val weather = state.weather
                    
                    // Update background
                    (activity as? MainActivity)?.setBackground(weather.isDay)
                    
                    // Update UI
                    binding.textCityName.text = weather.cityName
                    binding.textCountry.text = listOfNotNull(weather.admin1, weather.country).joinToString(", ")
                    binding.textTemperature.text = "${weather.temperature.toInt()}°"
                    binding.textCondition.text = weather.weatherDescription
                    binding.textHighLow.text = "H:${weather.highTemp.toInt()}° L:${weather.lowTemp.toInt()}°"
                    binding.textFeelsLike.text = "${weather.apparentTemperature.toInt()}°"
                    binding.textHumidity.text = "${weather.humidity}%"
                    binding.textWind.text = "${weather.windSpeed.toInt()} km/h"
                    
                    WeatherIconHelper.loadWeatherIcon(binding.imageWeather, weather.weatherCode, weather.isDay)
                    
                    hourlyAdapter.submitList(weather.hourlyForecast)
                    dailyAdapter.submitList(weather.dailyForecast)
                }
                is CityDetailViewModel.WeatherState.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.loadingOverlay.visibility = View.GONE
                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun loadWeather() {
        binding.loadingOverlay.visibility = View.VISIBLE
        viewModel.loadWeather(
            latitude = latitude.toDouble(),
            longitude = longitude.toDouble(),
            cityName = cityName,
            country = country,
            admin1 = admin1
        )
    }
    
    private fun saveCity() {
        val city = SavedCity(
            name = cityName,
            country = country,
            admin1 = admin1,
            latitude = latitude.toDouble(),
            longitude = longitude.toDouble(),
            timezone = null
        )
        
        CoroutineScope(Dispatchers.Main).launch {
            WeatherApp.instance.repository.saveCity(city)
            Toast.makeText(context, "City saved!", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
