package com.antifragile.weather.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.antifragile.weather.R
import android.content.Intent
import android.widget.PopupMenu
import com.antifragile.weather.databinding.FragmentHomeBinding
import com.antifragile.weather.AuthManager
import coil.load
import coil.transform.CircleCropTransformation
import android.widget.Toast
import com.antifragile.weather.LoginActivity
import com.antifragile.weather.ui.MainActivity
import com.antifragile.weather.util.LocationHelper
import com.antifragile.weather.util.WeatherIconHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var locationHelper: LocationHelper
    
    private val hourlyAdapter = HourlyAdapter()
    private val dailyAdapter = DailyAdapter()
    
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {
                loadCurrentLocationWeather()
            }
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                loadCurrentLocationWeather()
            }
            else -> {
                showPermissionRequired()
            }
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        locationHelper = LocationHelper(requireContext())
        
        setupUI()
        setupObservers()
        checkLocationPermission()
    }
    
    private fun setupUI() {
        // Setup RecyclerViews
        binding.recyclerHourly.adapter = hourlyAdapter
        binding.recyclerDaily.adapter = dailyAdapter
        
        // Pull to refresh
        binding.swipeRefresh.setOnRefreshListener {
            loadCurrentLocationWeather()
        }
        
        // Search bar click — go directly to Search
        binding.searchBar.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_search)
        }

        // Load profile avatar from Firebase user photoURL (or placeholder) and show popup menu on click
        val photoUrl = AuthManager.getCurrentUser()?.photoUrl
        if (photoUrl != null) {
            binding.profileAvatarImg.load(photoUrl) {
                transformations(CircleCropTransformation())
            }
        } else {
            binding.profileAvatarImg.setImageResource(R.drawable.ic_account_circle)
        }

        binding.profileAvatarContainer.setOnClickListener { view ->
            val popup = PopupMenu(requireContext(), view)
            popup.menuInflater.inflate(R.menu.menu_profile, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_profile -> {
                        // Open ProfileActivity
                        val intent = Intent(requireContext(), com.antifragile.weather.ui.profile.ProfileActivity::class.java)
                        startActivity(intent)
                        true
                    }
                    R.id.menu_logout -> {
                        AuthManager.signOut()
                        val intent = Intent(requireContext(), LoginActivity::class.java)
                        startActivity(intent)
                        requireActivity().finish()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
        
        // Cities button — go to Saved Cities
        binding.btnCities.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_savedCities)
        }

        // (add-city button removed)
        
        // Grant permission button
        binding.btnGrantPermission.setOnClickListener {
            requestLocationPermission()
        }
    }
    
    private fun setupObservers() {
        viewModel.weatherState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HomeViewModel.WeatherState.Loading -> {
                    binding.swipeRefresh.isRefreshing = true
                    binding.permissionView.visibility = View.GONE
                    // Keep loading overlay visible during initial load
                    binding.loadingOverlay.visibility = View.VISIBLE
                }
                is HomeViewModel.WeatherState.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.loadingOverlay.visibility = View.GONE
                    binding.permissionView.visibility = View.GONE
                    binding.contentContainer.visibility = View.VISIBLE
                    
                    val weather = state.weather
                    
                    // Update background
                    (activity as? MainActivity)?.setBackground(weather.isDay)
                    
                    // Update UI
                    binding.textCityName.text = weather.cityName
                    binding.textTemperature.text = "${weather.temperature.toInt()}°"
                    binding.textCondition.text = weather.weatherDescription
                    binding.textHighLow.text = "H:${weather.highTemp.toInt()}° L:${weather.lowTemp.toInt()}°"
                    binding.textFeelsLike.text = "${weather.apparentTemperature.toInt()}°"
                    binding.textHumidity.text = "${weather.humidity}%"
                    binding.textWind.text = "${weather.windSpeed.toInt()} km/h"
                    
                    // Load weather icon
                    WeatherIconHelper.loadWeatherIcon(binding.imageWeather, weather.weatherCode, weather.isDay)
                    
                    // Update adapters
                    hourlyAdapter.submitList(weather.hourlyForecast)
                    dailyAdapter.submitList(weather.dailyForecast)
                }
                is HomeViewModel.WeatherState.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.loadingOverlay.visibility = View.GONE
                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun checkLocationPermission() {
        when {
            hasLocationPermission() -> {
                loadCurrentLocationWeather()
            }
            else -> {
                requestLocationPermission()
            }
        }
    }
    
    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun requestLocationPermission() {
        locationPermissionRequest.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
    
    private fun loadCurrentLocationWeather() {
        binding.permissionView.visibility = View.GONE
        binding.loadingOverlay.visibility = View.VISIBLE
        
        CoroutineScope(Dispatchers.Main).launch {
            val location = locationHelper.getCurrentLocation()
            if (location != null) {
                // Reverse geocode to get actual city name
                val cityInfo = locationHelper.getCityName(location.latitude, location.longitude)
                val cityName = cityInfo?.first ?: "Current Location"
                val country = cityInfo?.second
                val admin1 = cityInfo?.third
                
                viewModel.loadWeatherForLocation(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    cityName = cityName,
                    country = country,
                    admin1 = admin1
                )
            } else {
                binding.loadingOverlay.visibility = View.GONE
                Toast.makeText(context, "Unable to get location", Toast.LENGTH_SHORT).show()
                // Load default location (New York)
                viewModel.loadWeatherForLocation(
                    latitude = 40.7128,
                    longitude = -74.0060,
                    cityName = "New York",
                    country = "United States"
                )
            }
        }
    }
    
    private fun showPermissionRequired() {
        binding.loadingOverlay.visibility = View.GONE
        binding.contentContainer.visibility = View.GONE
        binding.permissionView.visibility = View.VISIBLE
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
