package com.example.weather_android_app

data class WeatherData(
    val city: String,
    val description: String,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double,
    val icon: String,
    val conditionId: Int
)
