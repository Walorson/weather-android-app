
package com.example.weather_android_app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class WeatherDetailsActivity : ComponentActivity() {

    companion object {

        const val EXTRA_CITY = "city"

        const val EXTRA_CITY_NOT_FOUND = "city_not_found"

        const val EXTRA_LATITUDE = "latitude"

        const val EXTRA_LONGITUDE = "longitude"
    }

    private lateinit var viewModel: WeatherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Odebranie miasta z Intent
        val city = intent.getStringExtra(EXTRA_CITY)
            .orEmpty()
            .trim()
            .ifBlank { "Moja lokalizacja" }

        val latitude = intent.getDoubleExtra(
            EXTRA_LATITUDE,
            Double.NaN
        ).takeIf { it.isFinite() && it in -90.0..90.0 }

        val longitude = intent.getDoubleExtra(
            EXTRA_LONGITUDE,
            Double.NaN
        ).takeIf { it.isFinite() && it in -180.0..180.0 }

        // Kontekst aplikacji, a nie aktywności
        val appContext = applicationContext

        // Fabryka ViewModel

        val factory = viewModelFactory {

            initializer {

                WeatherViewModel(

                    city = city,

                    saveCity = { validCity ->

                        WeatherPreferences.saveCity(
                            appContext,
                            validCity
                        )
                    },

                    networkMonitor = NetworkMonitor(appContext),

                    latitude = latitude,

                    longitude = longitude,

                    onWeatherChanged = { oldWeather, newWeather ->

                        WeatherNotifications.showWeatherChange(
                            context = appContext,
                            oldWeather = oldWeather,
                            newWeather = newWeather
                        )
                    }
                )
            }
        }

        // Utworzenie lub odzyskanie istniejącego ViewModel
        viewModel = ViewModelProvider(
            this,
            factory
        )[WeatherViewModel::class.java]

        setContent {

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1976D2),
                    surface = Color.White
                )
            ) {

                // Obserwowanie stanu ViewModel
                val uiState by viewModel.uiState
                    .collectAsStateWithLifecycle()

                val isOnline by viewModel.isOnline
                    .collectAsStateWithLifecycle()

                // Obsługa powrotu przy błędzie 404
                LaunchedEffect(uiState) {

                    val state = uiState

                    if (state is WeatherUiState.CityNotFound) {

                        val resultIntent = Intent().apply {

                            putExtra(
                                EXTRA_CITY_NOT_FOUND,
                                state.city
                            )
                        }

                        setResult(
                            RESULT_OK,
                            resultIntent
                        )

                        finish()
                    }
                }

                // Wyświetlanie interfejsu
                WeatherDetailsScreen(
                    city = city,
                    uiState = uiState,
                    isOnline = isOnline,
                    onRetry = viewModel::retry,
                    onRefresh = viewModel::refresh
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()

        viewModel.setScreenVisible(true)
    }

    override fun onStop() {

        viewModel.setScreenVisible(false)

        super.onStop()
    }
}
