
package com.example.weather_android_app

sealed interface WeatherUiState {

    object Loading : WeatherUiState

    data class Success(
        val weather: WeatherData,
        val updatedAtMillis: Long,
        val isRefreshing: Boolean = false,
        val refreshError: String? = null
    ) : WeatherUiState

    data class Error(
        val message: String
    ) : WeatherUiState

    data class CityNotFound(
        val city: String
    ) : WeatherUiState
}
