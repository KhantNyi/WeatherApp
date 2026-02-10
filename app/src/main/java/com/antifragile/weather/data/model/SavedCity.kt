package com.antifragile.weather.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_cities")
data class SavedCity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val country: String?,
    val admin1: String?, // State/Province
    val latitude: Double,
    val longitude: Double,
    val timezone: String?,
    val orderIndex: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)
