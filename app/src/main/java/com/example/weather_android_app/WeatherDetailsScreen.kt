
package com.example.weather_android_app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalContext

@Composable
fun WeatherDetailsScreen(
    city: String,
    onCityNotFound: (String) -> Unit
) {
    val context = LocalContext.current
    // Dane pogodowe
    var weatherData by remember(city) {
        mutableStateOf<WeatherData?>(null)
    }

    // Stan ładowania
    var isLoading by remember(city) {
        mutableStateOf(true)
    }

    // Komunikat błędu
    var errorMessage by remember(city) {
        mutableStateOf<String?>(null)
    }

    // Licznik ponowienia zapytania
    var retryCount by remember(city) {
        mutableIntStateOf(0)
    }

    // Uruchomienie korutyny

    LaunchedEffect(city, retryCount) {

        isLoading = true
        errorMessage = null
        weatherData = null

        try {

            // Pobranie pogody
            weatherData = WeatherApi.getWeather(city)

            // Zapis ostatniego poprawnego miasta
            WeatherPreferences.saveCity(
                context,
                city.trim()
            )

        } catch (e: WeatherApiException) {

            if (e.responseCode == 404) {

                // Powrót do MainActivity
                onCityNotFound(city)

            } else {

                errorMessage = e.message
            }

        } catch (e: SocketTimeoutException) {

            errorMessage = "Przekroczono czas oczekiwania."

        } catch (e: IOException) {

            errorMessage = "Sprawdź połączenie z Internetem."

        } catch (e: SerializationException) {

            errorMessage = "Nie udało się odczytać danych pogodowych."

        } finally {

            isLoading = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF64B5F6),
                        Color(0xFFBBDEFB),
                        Color(0xFFEAF7FF)
                    )
                )
            )
    ) {

        // Nasze animowane chmury
        AnimatedClouds(
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            // Nazwa miasta
            Text(
                text = weatherData?.city ?: city,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF124477),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {

                // STAN ŁADOWANIA

                isLoading -> {

                    Spacer(modifier = Modifier.height(60.dp))

                    CircularProgressIndicator(
                        color = Color(0xFF1976D2),
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Pobieranie pogody...",
                        fontSize = 18.sp,
                        color = Color(0xFF124477)
                    )
                }

                // STAN BŁĘDU

                errorMessage != null -> {

                    Spacer(modifier = Modifier.height(30.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = errorMessage.orEmpty(),
                                color = Color(0xFF124477),
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(
                                modifier = Modifier.height(20.dp)
                            )

                            Button(
                                onClick = {
                                    retryCount++
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1976D2)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Spróbuj ponownie")
                            }
                        }
                    }
                }

                // POPRAWNIE POBRANE DANE

                else -> {

                    weatherData?.let { weather ->

                        // Warunek pogodowy
                        Text(
                            text = weather.description,
                            fontSize = 20.sp,
                            color = Color(0xFF1565C0),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Temperatura
                        Text(
                            text = "${weather.temperature.roundToInt()}°C",
                            fontSize = 76.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF124477)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        WeatherCloudCard(
                            title = "Odczuwalna",
                            value = "${weather.feelsLike.roundToInt()}°C"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        WeatherCloudCard(
                            title = "Wilgotność",
                            value = "${weather.humidity}%"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        WeatherCloudCard(
                            title = "Ciśnienie",
                            value = "${weather.pressure} hPa"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        WeatherCloudCard(
                            title = "Wiatr",
                            value = "${weather.windSpeed.roundToInt()} km/h"
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
