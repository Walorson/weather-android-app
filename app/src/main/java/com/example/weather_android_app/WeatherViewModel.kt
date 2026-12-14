
package com.example.weather_android_app

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.selects.onTimeout
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.net.SocketTimeoutException

class WeatherViewModel(
    private val city: String,
    private val saveCity: (String) -> Unit
) : ViewModel() {

    companion object {

        // 5 minut w milisekundach
        private const val REFRESH_INTERVAL = 5 * 60 * 1000L

        // Minimalny czas animacji odświeżania
        private const val MIN_REFRESH_DURATION = 1000L
    }

    private val _uiState =
        MutableStateFlow<WeatherUiState>(
            WeatherUiState.Loading
        )

    val uiState: StateFlow<WeatherUiState> =
        _uiState.asStateFlow()

    // Czy ekran pogodowy jest widoczny?
    private var isScreenVisible = false

    // Pozostały czas do odświeżenia
    private var remainingMillis = REFRESH_INTERVAL

    // Moment rozpoczęcia lub wznowienia odliczania
    private var countdownStartedAt: Long? = null

    // Czy użytkownik zażądał odświeżenia?
    private var requestPending = false

    // Sygnał wybudzający główną korutynę
    private val wakeUp = Channel<Unit>(Channel.CONFLATED)

    init {

        // Jedna główna korutyna obsługująca ekran
        viewModelScope.launch {
            runWeatherLoop()
        }
    }

    // GŁÓWNA PĘTLA EKRANU

    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun runWeatherLoop() {

        // Pierwsze pobranie pogody
        loadWeather()

        while (currentCoroutineContext().isActive) {

            val state = _uiState.value

            // Jeżeli ekran jest w tle,
            // czekamy na jego ponowne otwarcie
            if (!isScreenVisible) {

                pauseCountdown()

                wakeUp.receive()

                continue
            }

            // Ręczne odświeżenie lub ponowienie zapytania
            if (requestPending) {

                requestPending = false

                when (state) {

                    is WeatherUiState.Success -> {
                        loadWeather(state)
                    }

                    is WeatherUiState.Error -> {
                        loadWeather()
                    }

                    else -> Unit
                }

                continue
            }

            // Nie odliczamy, jeśli nie mamy danych
            if (state !is WeatherUiState.Success) {

                pauseCountdown()

                wakeUp.receive()

                continue
            }

            // Rozpoczęcie lub wznowienie licznika
            if (countdownStartedAt == null) {

                countdownStartedAt =
                    SystemClock.elapsedRealtime()
            }

            val remaining = getRemainingTime()

            // Koniec odliczania
            if (remaining <= 0L) {

                // Automatyczne odświeżenie
                loadWeather(state)

                continue
            }

            // Oczekiwanie na:
            // 1. Zmianę widoczności ekranu
            // 2. Ręczne odświeżenie
            // 3. Zakończenie odliczania
            select<Unit> {

                wakeUp.onReceive {
                    // Ponownie sprawdzamy stan
                }

                onTimeout(remaining) {
                    // Czas odświeżyć pogodę
                }
            }
        }
    }

    // OBSŁUGA LICZNIKA

    private fun getRemainingTime(): Long {

        val startedAt = countdownStartedAt
            ?: return remainingMillis

        val elapsed =
            SystemClock.elapsedRealtime() - startedAt

        return (remainingMillis - elapsed)
            .coerceAtLeast(0L)
    }

    private fun pauseCountdown() {

        remainingMillis = getRemainingTime()

        countdownStartedAt = null
    }

    private fun resetCountdown() {

        remainingMillis = REFRESH_INTERVAL

        countdownStartedAt = null
    }

    // WIDOCZNOŚĆ EKRANU

    fun setScreenVisible(visible: Boolean) {

        if (isScreenVisible == visible) return

        isScreenVisible = visible

        if (!visible) {

            // Zachowanie pozostałego czasu
            pauseCountdown()
        }

        // Informujemy główną korutynę o zmianie
        wakeUp.trySend(Unit)
    }

    // POBIERANIE POGODY

    private suspend fun loadWeather(
        previousState: WeatherUiState.Success? = null
    ) {

        // Podczas zapytania licznik nie odlicza
        resetCountdown()

        if (previousState == null) {

            _uiState.value = WeatherUiState.Loading

        } else {

            _uiState.value = previousState.copy(
                isRefreshing = true,
                refreshError = null
            )
        }

        try {

            val weather = fetchWeather(
                isRefreshing = previousState != null
            )

            saveCity(city.trim())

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

    // MINIMALNY CZAS ANIMACJI ODŚWIEŻANIA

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

    // OBSŁUGA BŁĘDÓW

    private fun handleError(
        message: String,
        previousState: WeatherUiState.Success?
    ) {

        if (previousState != null) {

            // Zachowanie poprzednich danych i godziny
            _uiState.value = previousState.copy(
                isRefreshing = false,
                refreshError =
                    "Nie udało się odświeżyć pogody. $message"
            )

        } else {

            _uiState.value = WeatherUiState.Error(
                message = message
            )
        }
    }

    // RĘCZNE ODŚWIEŻENIE

    fun refresh() {

        val state = _uiState.value

        if (state is WeatherUiState.Success &&
            !state.isRefreshing &&
            !requestPending
        ) {

            requestPending = true

            wakeUp.trySend(Unit)
        }
    }

    // PONOWIENIE PIERWSZEGO ZAPYTANIA

    fun retry() {

        if (_uiState.value is WeatherUiState.Error &&
            !requestPending
        ) {

            requestPending = true

            wakeUp.trySend(Unit)
        }
    }
}
