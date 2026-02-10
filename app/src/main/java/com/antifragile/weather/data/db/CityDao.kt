package com.antifragile.weather.data.db

import androidx.room.*
import com.antifragile.weather.data.model.SavedCity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    
    @Query("SELECT * FROM saved_cities ORDER BY orderIndex ASC, addedAt DESC")
    fun getAllCities(): Flow<List<SavedCity>>
    
    @Query("SELECT * FROM saved_cities ORDER BY orderIndex ASC, addedAt DESC")
    suspend fun getAllCitiesList(): List<SavedCity>
    
    @Query("SELECT * FROM saved_cities WHERE id = :id")
    suspend fun getCityById(id: Long): SavedCity?
    
    @Query("SELECT * FROM saved_cities WHERE latitude = :lat AND longitude = :lon LIMIT 1")
    suspend fun getCityByLocation(lat: Double, lon: Double): SavedCity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: SavedCity): Long
    
    @Update
    suspend fun updateCity(city: SavedCity)
    
    @Delete
    suspend fun deleteCity(city: SavedCity)
    
    @Query("DELETE FROM saved_cities WHERE id = :id")
    suspend fun deleteCityById(id: Long)
    
    @Query("SELECT COUNT(*) FROM saved_cities")
    suspend fun getCityCount(): Int
}
