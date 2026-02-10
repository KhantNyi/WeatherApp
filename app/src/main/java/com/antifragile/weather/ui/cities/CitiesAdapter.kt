package com.antifragile.weather.ui.cities

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.antifragile.weather.data.model.CityWeather
import com.antifragile.weather.data.model.SavedCity
import com.antifragile.weather.databinding.ItemCityBinding

class CitiesAdapter(
    private val onCityClick: (SavedCity, CityWeather?) -> Unit
) : ListAdapter<Pair<SavedCity, CityWeather?>, CitiesAdapter.CityViewHolder>(CityDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val binding = ItemCityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CityViewHolder(binding, onCityClick)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CityViewHolder(
        private val binding: ItemCityBinding,
        private val onCityClick: (SavedCity, CityWeather?) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Pair<SavedCity, CityWeather?>) {
            val (city, weather) = item
            
            binding.textCityName.text = city.name
            binding.textCountry.text = listOfNotNull(city.admin1, city.country).joinToString(", ")
            
            if (weather != null) {
                binding.textTemperature.text = "${weather.temperature.toInt()}°"
                binding.textCondition.text = weather.weatherDescription
                binding.textHighLow.text = "H:${weather.highTemp.toInt()}° L:${weather.lowTemp.toInt()}°"
            } else {
                binding.textTemperature.text = "--°"
                binding.textCondition.text = "Loading..."
                binding.textHighLow.text = ""
            }
            
            binding.root.setOnClickListener {
                onCityClick(city, weather)
            }
        }
    }

    class CityDiffCallback : DiffUtil.ItemCallback<Pair<SavedCity, CityWeather?>>() {
        override fun areItemsTheSame(
            oldItem: Pair<SavedCity, CityWeather?>,
            newItem: Pair<SavedCity, CityWeather?>
        ): Boolean {
            return oldItem.first.id == newItem.first.id
        }

        override fun areContentsTheSame(
            oldItem: Pair<SavedCity, CityWeather?>,
            newItem: Pair<SavedCity, CityWeather?>
        ): Boolean {
            return oldItem == newItem
        }
    }
}
