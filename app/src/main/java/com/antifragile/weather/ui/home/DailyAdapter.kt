package com.antifragile.weather.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.antifragile.weather.data.model.DailyForecast
import com.antifragile.weather.databinding.ItemDailyBinding
import com.antifragile.weather.util.WeatherIconHelper

class DailyAdapter : ListAdapter<DailyForecast, DailyAdapter.DailyViewHolder>(DailyDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyViewHolder {
        val binding = ItemDailyBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DailyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DailyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DailyViewHolder(
        private val binding: ItemDailyBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DailyForecast) {
            binding.textDay.text = item.displayDay
            binding.textHigh.text = "${item.highTemp.toInt()}°"
            binding.textLow.text = "${item.lowTemp.toInt()}°"
            
            if (item.precipitationProbability > 0) {
                binding.textPrecipitation.text = "${item.precipitationProbability}%"
            } else {
                binding.textPrecipitation.text = ""
            }
            
            WeatherIconHelper.loadWeatherIcon(binding.imageWeather, item.weatherCode, true)
        }
    }

    class DailyDiffCallback : DiffUtil.ItemCallback<DailyForecast>() {
        override fun areItemsTheSame(oldItem: DailyForecast, newItem: DailyForecast): Boolean {
            return oldItem.date == newItem.date
        }

        override fun areContentsTheSame(oldItem: DailyForecast, newItem: DailyForecast): Boolean {
            return oldItem == newItem
        }
    }
}
