
package com.example.weather_android_app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.net.SocketTimeoutException

class WeatherViewModel(
    private val city: String,
    private val saveCity: (String) -> Unit
) : ViewModel() {

    // Wewnętrzny, modyfikowalny stan ekranu
    private val _uiState =
        MutableStateFlow<WeatherUiState>(
            WeatherUiState.Loading
        )

    // Publiczny stan tylko do odczytu
    val uiState: StateFlow<WeatherUiState> =
        _uiState.asStateFlow()

    // Wykonuje się przy utworzeniu ViewModel
    init {
        loadWeather()
    }

    private fun loadWeather() {

        _uiState.value = WeatherUiState.Loading

        viewModelScope.launch {

            try {

                // Pobranie danych pogodowych
                val weather = WeatherApi.getWeather(city)

                // Zapis ostatniego poprawnego miasta
                saveCity(city.trim())

                // Aktualizacja stanu ekranu
                _uiState.value =
                    WeatherUiState.Success(weather)

            } catch (e: WeatherApiException) {

                if (e.responseCode == 404) {

                    _uiState.value =
                        WeatherUiState.CityNotFound(city)

                } else {

                    _uiState.value =
                        WeatherUiState.Error(
                            e.message ?: "Błąd serwera."
                        )
                }

            } catch (e: SocketTimeoutException) {

                _uiState.value =
                    WeatherUiState.Error(
                        "Przekroczono czas oczekiwania."
                    )

            } catch (e: IOException) {

                _uiState.value =
                    WeatherUiState.Error(
                        "Sprawdź połączenie z Internetem."
                    )

            } catch (e: SerializationException) {

                _uiState.value =
                    WeatherUiState.Error(
                        "Nie udało się odczytać danych pogodowych."
                    )
            }
        }
    }

    // Ponowienie zapytania po wystąpieniu błędu
    fun retry() {

        if (_uiState.value is WeatherUiState.Error) {
            loadWeather()
        }
    }
}
