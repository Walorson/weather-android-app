package com.example.weather_android_app

import kotlin.math.abs

object WeatherChangeDetector {

    private const val TEMPERATURE_THRESHOLD = 3.0

    fun hasSignificantChange(
        oldWeather: WeatherData,
        newWeather: WeatherData
    ): Boolean {

        val conditionChanged =
            oldWeather.conditionId != newWeather.conditionId

        val temperatureChanged = abs(
            newWeather.temperature - oldWeather.temperature
        ) >= TEMPERATURE_THRESHOLD

        return conditionChanged || temperatureChanged
    }
}