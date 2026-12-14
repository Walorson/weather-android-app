
package com.example.weather_android_app

sealed interface WeatherUiState {

    // Pobieranie danych
    object Loading : WeatherUiState

    // Poprawnie pobrane dane
    data class Success(
        val weather: WeatherData
    ) : WeatherUiState

    // Błąd wymagający wyświetlenia komunikatu
    data class Error(
        val message: String
    ) : WeatherUiState

    // Nie znaleziono miasta - HTTP 404
    data class CityNotFound(
        val city: String
    ) : WeatherUiState
}
