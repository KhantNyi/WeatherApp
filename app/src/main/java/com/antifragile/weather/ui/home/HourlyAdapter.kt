package com.antifragile.weather.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.antifragile.weather.data.model.HourlyForecast
import com.antifragile.weather.databinding.ItemHourlyBinding
import com.antifragile.weather.util.WeatherIconHelper

class HourlyAdapter : ListAdapter<HourlyForecast, HourlyAdapter.HourlyViewHolder>(HourlyDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyViewHolder {
        val binding = ItemHourlyBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HourlyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HourlyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class HourlyViewHolder(
        private val binding: ItemHourlyBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HourlyForecast) {
            binding.textTime.text = item.displayTime
            binding.textTemp.text = "${item.temperature.toInt()}°"
            WeatherIconHelper.loadWeatherIcon(binding.imageWeather, item.weatherCode, item.isDay)
        }
    }

    class HourlyDiffCallback : DiffUtil.ItemCallback<HourlyForecast>() {
        override fun areItemsTheSame(oldItem: HourlyForecast, newItem: HourlyForecast): Boolean {
            return oldItem.time == newItem.time
        }

        override fun areContentsTheSame(oldItem: HourlyForecast, newItem: HourlyForecast): Boolean {
            return oldItem == newItem
        }
    }
}
