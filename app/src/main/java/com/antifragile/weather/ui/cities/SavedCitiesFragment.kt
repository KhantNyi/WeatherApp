package com.antifragile.weather.ui.cities

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.antifragile.weather.R
import com.antifragile.weather.databinding.FragmentSavedCitiesBinding

class SavedCitiesFragment : Fragment() {
    
    private var _binding: FragmentSavedCitiesBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: SavedCitiesViewModel by viewModels()
    private lateinit var citiesAdapter: CitiesAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedCitiesBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        setupObservers()
    }
    
    private fun setupUI() {
        citiesAdapter = CitiesAdapter { city, _ ->
            val bundle = bundleOf(
                "cityId" to city.id,
                "cityName" to city.name,
                "latitude" to city.latitude.toFloat(),
                "longitude" to city.longitude.toFloat(),
                "country" to city.country,
                "admin1" to city.admin1
            )
            findNavController().navigate(R.id.action_savedCities_to_cityDetail, bundle)
        }
        
        binding.recyclerCities.adapter = citiesAdapter
        
        // Swipe to delete
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false
            
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val city = citiesAdapter.currentList[position].first
                viewModel.deleteCity(city)
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.recyclerCities)
        
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.btnAdd.setOnClickListener {
            findNavController().navigate(R.id.action_savedCities_to_search)
        }
    }
    
    private fun setupObservers() {
        viewModel.citiesWithWeather.observe(viewLifecycleOwner) { cities ->
            citiesAdapter.submitList(cities)
            binding.emptyState.visibility = if (cities.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerCities.visibility = if (cities.isEmpty()) View.GONE else View.VISIBLE
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
