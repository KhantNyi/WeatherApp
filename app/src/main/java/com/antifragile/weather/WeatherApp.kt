package com.antifragile.weather

import android.app.Application
import com.antifragile.weather.data.db.WeatherDatabase
import com.antifragile.weather.data.repository.WeatherRepository
import com.google.firebase.FirebaseApp

class WeatherApp : Application() {
    
    val database: WeatherDatabase by lazy { WeatherDatabase.getDatabase(this) }
    val repository: WeatherRepository by lazy { WeatherRepository(database.cityDao()) }
    
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        instance = this
    }
    
    companion object {
        lateinit var instance: WeatherApp
            private set
    }
}
