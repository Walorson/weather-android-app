
package com.example.weather_android_app

import android.os.SystemClock
import android.util.Log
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
    private val saveCity: (String) -> Unit,
    private val networkMonitor: NetworkMonitor,
    private val latitude: Double? = null,
    private val longitude: Double? = null,
    private val onWeatherChanged: (WeatherData, WeatherData) -> Unit
) : ViewModel() {

    companion object {

        // 5 minut w milisekundach
        private const val REFRESH_INTERVAL = 5 * 60 * 1000L

        // Minimalny czas animacji odświeżania
        private const val MIN_REFRESH_DURATION = 1000L
    }

    private val useLocation =
        latitude != null && longitude != null
    private val _uiState =
        MutableStateFlow<WeatherUiState>(
            WeatherUiState.Loading
        )

    val uiState: StateFlow<WeatherUiState> =
        _uiState.asStateFlow()

    private val _isOnline = MutableStateFlow(false)

    val isOnline: StateFlow<Boolean> =
        _isOnline.asStateFlow()

    // Czy ekran pogodowy jest widoczny?
    private var isScreenVisible = false

    // Pozostały czas do odświeżenia
    private var remainingMillis = REFRESH_INTERVAL

    // Moment rozpoczęcia lub wznowienia odliczania
    private var countdownStartedAt: Long? = null

    // Czy użytkownik zażądał odświeżenia?
    private var requestPending = true

    // Sygnał wybudzający główną korutynę
    private val wakeUp = Channel<Unit>(Channel.CONFLATED)

    init {
        Log.d("WeatherAppNetwork", "Utworzono ViewModel")

        networkMonitor.start(::onNetworkChanged)

        viewModelScope.launch {
            runWeatherLoop()
        }
    }

    // GŁÓWNA PĘTLA EKRANU


    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun runWeatherLoop() {

        while (currentCoroutineContext().isActive) {

            val state = _uiState.value

            // Ekran niewidoczny lub brak Internetu
            if (!isScreenVisible || !_isOnline.value) {

                pauseCountdown()

                wakeUp.receive()

                continue
            }

            // Oczekujące zapytanie
            if (requestPending) {

                requestPending = false

                when (state) {

                    is WeatherUiState.Success -> {

                        loadWeather(state)
                    }

                    is WeatherUiState.Error,
                    WeatherUiState.Loading -> {

                        loadWeather()
                    }

                    else -> Unit
                }

                continue
            }

            // Brak danych - nie uruchamiamy licznika
            if (state !is WeatherUiState.Success) {

                pauseCountdown()

                wakeUp.receive()

                continue
            }

            // Rozpoczęcie lub wznowienie odliczania
            if (countdownStartedAt == null) {

                countdownStartedAt =
                    SystemClock.elapsedRealtime()
            }

            val remaining = getRemainingTime()

            // Automatyczne odświeżenie
            if (remaining <= 0L) {

                loadWeather(state)

                continue
            }

            // Oczekiwanie na zdarzenie lub koniec licznika
            select<Unit> {

                wakeUp.onReceive {
                    // Zmiana stanu aplikacji
                }

                onTimeout(remaining) {
                    // Upłynął czas do odświeżenia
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

        if (!networkMonitor.isConnected()) {

            onNetworkChanged(false)

            return
        }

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

            if (!useLocation) {
                saveCity(city.trim())
            }

            _uiState.value = WeatherUiState.Success(
                weather = weather,
                updatedAtMillis = System.currentTimeMillis(),
                isRefreshing = false,
                refreshError = null
            )

            if (previousState != null) {

                val oldWeather = previousState.weather

                if (oldWeather.conditionId != weather.conditionId) {

                    onWeatherChanged(
                        oldWeather,
                        weather
                    )
                }
            }

        } catch (e: WeatherApiException) {

            if (
                e.responseCode == 404 &&
                previousState == null &&
                !useLocation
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

            return WeatherApi.getWeather(
                city = city,
                latitude = latitude,
                longitude = longitude
            )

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

        // Blokada odświeżania bez Internetu
        if (!_isOnline.value || !isScreenVisible) return

        val state = _uiState.value

        if (state is WeatherUiState.Success &&
            !state.isRefreshing &&
            !requestPending
        ) {

            requestPending = true

            wakeUp.trySend(Unit)
        }
    }

    fun retry() {

        if (!_isOnline.value || !isScreenVisible) return

        if (_uiState.value is WeatherUiState.Error &&
            !requestPending
        ) {

            requestPending = true

            wakeUp.trySend(Unit)
        }
    }

    private fun onNetworkChanged(connected: Boolean) {
        Log.d(
            "WeatherAppNetwork",
            "ViewModel otrzymał stan: $connected"
        )
        // Ignorowanie powtarzających się zdarzeń
        if (_isOnline.value == connected) return

        _isOnline.value = connected

        if (!connected) {

            // Utracono Internet
            pauseCountdown()

            requestPending = false

        } else {

            // Odzyskano Internet
            // Zaplanuj automatyczne pobranie pogody
            if (_uiState.value !is WeatherUiState.CityNotFound) {

                requestPending = true
            }
        }

        // Wybudzenie głównej korutyny
        wakeUp.trySend(Unit)
    }

    override fun onCleared() {

        networkMonitor.stop()

        wakeUp.close()

        super.onCleared()
    }
}
