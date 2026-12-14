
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
import android.os.SystemClock
import kotlinx.coroutines.delay

class WeatherViewModel(
    private val city: String,
    private val saveCity: (String) -> Unit
) : ViewModel() {

    companion object {
        private const val MIN_REFRESH_DURATION = 1000L
    }
    private val _uiState =
        MutableStateFlow<WeatherUiState>(
            WeatherUiState.Loading
        )

    val uiState: StateFlow<WeatherUiState> =
        _uiState.asStateFlow()

    init {
        loadWeather()
    }

    private fun loadWeather(
        previousState: WeatherUiState.Success? = null
    ) {

        // Pierwsze pobranie danych
        if (previousState == null) {

            _uiState.value = WeatherUiState.Loading

        } else {

            // Odświeżanie bez usuwania danych
            _uiState.value = previousState.copy(
                isRefreshing = true,
                refreshError = null
            )
        }

        viewModelScope.launch {

            try {

                // Nowe zapytanie do API
                val weather = fetchWeather(
                    isRefreshing = previousState != null
                )

                // Zapis ostatniego poprawnego miasta
                saveCity(city.trim())

                // Zapis nowych danych i czasu aktualizacji
                _uiState.value = WeatherUiState.Success(
                    weather = weather,
                    updatedAtMillis = System.currentTimeMillis(),
                    isRefreshing = false,
                    refreshError = null
                )

            } catch (e: WeatherApiException) {

                if (e.responseCode == 404 &&
                    previousState == null
                ) {

                    _uiState.value =
                        WeatherUiState.CityNotFound(city)

                } else {

                    handleError(
                        e.message ?: "Błąd serwera.",
                        previousState
                    )
                }

            } catch (e: SocketTimeoutException) {

                handleError(
                    "Przekroczono czas oczekiwania.",
                    previousState
                )

            } catch (e: IOException) {

                handleError(
                    "Sprawdź połączenie z Internetem.",
                    previousState
                )

            } catch (e: SerializationException) {

                handleError(
                    "Nie udało się odczytać danych pogodowych.",
                    previousState
                )
            }
        }
    }

    // Obsługa nieudanego zapytania
    private fun handleError(
        message: String,
        previousState: WeatherUiState.Success?
    ) {

        if (previousState != null) {

            // Zachowanie poprzednich danych
            _uiState.value = previousState.copy(
                isRefreshing = false,
                refreshError = "Nie udało się odświeżyć pogody. $message"
            )

        } else {

            // Brak wcześniejszych danych
            _uiState.value = WeatherUiState.Error(
                message = message
            )
        }
    }

    // Odświeżenie pogody gestem
    fun refresh() {

        val currentState = _uiState.value

        if (currentState is WeatherUiState.Success &&
            !currentState.isRefreshing
        ) {

            loadWeather(
                previousState = currentState
            )
        }
    }

    // Ponowienie pierwszego zapytania
    fun retry() {

        if (_uiState.value is WeatherUiState.Error) {
            loadWeather()
        }
    }

    private suspend fun fetchWeather(
        isRefreshing: Boolean
    ): WeatherData {

        val startTime = SystemClock.elapsedRealtime()

        try {

            return WeatherApi.getWeather(city)

        } finally {

            if (isRefreshing) {

                val elapsedTime =
                    SystemClock.elapsedRealtime() - startTime

                val remainingTime =
                    MIN_REFRESH_DURATION - elapsedTime

                if (remainingTime > 0) {
                    delay(remainingTime)
                }
            }
        }
    }
}