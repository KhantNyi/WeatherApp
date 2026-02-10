# Weather App

A beautiful native Android weather application built with Kotlin, featuring a modern UI inspired by Apple Weather.

## Features

- 🌤️ **Current Location Weather**: Automatically displays weather for your current location
- 🔍 **City Search**: Search and add any city worldwide
- 📋 **Saved Cities**: Manage your favorite cities with swipe-to-delete
- 📅 **7-Day Forecast**: Daily weather predictions
- ⏰ **Hourly Forecast**: 24-hour detailed forecast
- 🎨 **Dynamic Backgrounds**: Day/night themed gradients
- 🌡️ **Weather Details**: Feels like, humidity, wind speed

## Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM with Repository pattern
- **UI**: Material Design 3, View Binding
- **Navigation**: Jetpack Navigation Component
- **Networking**: Retrofit + OkHttp
- **Database**: Room
- **Image Loading**: Coil (with SVG support)
- **Location**: Google Play Services Location
- **API**: Open-Meteo (free, no API key required)

## Getting Started

### Import in Android Studio

1. Open Android Studio
2. Select **File → Open**
3. Navigate to this folder and click **OK**
4. Wait for Gradle sync to complete
5. Click **Run** (green play button) or press `Shift + F10`

### Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- Android device or emulator with API 26+ (Android 8.0)

### Permissions

The app requires the following permissions:
- **Internet**: For fetching weather data
- **Location**: For current location weather (optional, prompts on first launch)

## Project Structure

```
app/src/main/java/com/antifragile/weather/
├── data/
│   ├── api/           # Retrofit services
│   ├── db/            # Room database
│   ├── model/         # Data classes
│   └── repository/    # Repository pattern
├── ui/
│   ├── home/          # Home screen (current weather)
│   ├── cities/        # Saved cities list
│   ├── detail/        # City detail view
│   └── search/        # City search
├── util/              # Helper classes
├── MainActivity.kt
└── WeatherApp.kt      # Application class
```

## API

This app uses [Open-Meteo](https://open-meteo.com/) - a free, open-source weather API that requires no API key.

## Weather Icons

Weather icons are loaded from [Basmilius Weather Icons](https://github.com/basmilius/weather-icons) - beautiful animated SVG weather icons.

## License

This project is for educational purposes.
