package com.example.weather_android_app

import kotlinx.serialization.json.Json

object WeatherJson {

    val instance = Json {
        ignoreUnknownKeys = true
    }
}
