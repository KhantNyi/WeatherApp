package com.antifragile.weather.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.antifragile.weather.data.model.GeocodingResult
import com.antifragile.weather.databinding.ItemSearchResultBinding

class SearchResultsAdapter(
    private val onResultClick: (GeocodingResult) -> Unit
) : ListAdapter<GeocodingResult, SearchResultsAdapter.ResultViewHolder>(ResultDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
        val binding = ItemSearchResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ResultViewHolder(binding, onResultClick)
    }

    override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ResultViewHolder(
        private val binding: ItemSearchResultBinding,
        private val onResultClick: (GeocodingResult) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GeocodingResult) {
            binding.textCityName.text = item.name
            binding.textLocation.text = listOfNotNull(item.admin1, item.country).joinToString(", ")
            
            binding.root.setOnClickListener {
                onResultClick(item)
            }
        }
    }

    class ResultDiffCallback : DiffUtil.ItemCallback<GeocodingResult>() {
        override fun areItemsTheSame(oldItem: GeocodingResult, newItem: GeocodingResult): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: GeocodingResult, newItem: GeocodingResult): Boolean {
            return oldItem == newItem
        }
    }
}
