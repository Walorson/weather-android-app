
package com.example.weather_android_app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailsScreen(
    city: String,
    uiState: WeatherUiState,
    isOnline: Boolean,
    onRetry: () -> Unit,
    onRefresh: () -> Unit
) {

    val isRefreshing = isOnline &&
            (uiState as? WeatherUiState.Success)
                ?.isRefreshing == true

    val canRefresh = isOnline &&
            uiState is WeatherUiState.Success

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

        // Animowane chmury w tle
        AnimatedClouds(
            modifier = Modifier.matchParentSize()
        )

        // Obsługa gestu odświeżania
        PullToRefreshBox(

            isRefreshing = isRefreshing,

            onRefresh = {
                if (canRefresh) {
                    onRefresh()
                }
            },

            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = 24.dp,
                        vertical = 24.dp
                    ),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Spacer(modifier = Modifier.height(16.dp))

                if (!isOnline) {

                    OfflineBanner(
                        hasWeatherData =
                            uiState is WeatherUiState.Success
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Nazwa miasta
                Text(
                    text = if (
                        uiState is WeatherUiState.Success
                    ) {
                        uiState.weather.city
                    } else {
                        city
                    },
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF124477),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                when (uiState) {

                    // PIERWSZE ŁADOWANIE

                    WeatherUiState.Loading -> {

                        Spacer(modifier = Modifier.height(60.dp))

                        if (isOnline) {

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

                        } else {

                            Text(
                                text = "Pogoda zostanie pobrana automatycznie po odzyskaniu połączenia.",
                                fontSize = 16.sp,
                                color = Color(0xFF124477),
                                textAlign = TextAlign.Center
                            )
                        }
                    }


                    // POBRANA POGODA

                    is WeatherUiState.Success -> {

                        val weather = uiState.weather

                        Text(
                            text = weather.description,
                            fontSize = 20.sp,
                            color = Color(0xFF1565C0),
                            textAlign = TextAlign.Center
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )


                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            WeatherIcon(
                                icon = weather.icon,
                                description = weather.description
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Text(
                                text = "${weather.temperature.roundToInt()}°C",
                                fontSize = 76.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF124477)
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        // Czas ostatniej aktualizacji
                        Text(
                            text = "Zaktualizowano o ${
                                formatUpdateTime(
                                    uiState.updatedAtMillis
                                )
                            }",
                            fontSize = 14.sp,
                            color = Color(0xFF124477),
                            textAlign = TextAlign.Center
                        )

                        // Błąd odświeżania
                        uiState.refreshError?.takeIf { isOnline }?.let { message ->

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = message,
                                fontSize = 13.sp,
                                color = Color(0xFFB3261E),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(24.dp)
                        )

                        WeatherCloudCard(
                            title = "Odczuwalna",
                            value = "${weather.feelsLike.roundToInt()}°C"
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        WeatherCloudCard(
                            title = "Wilgotność",
                            value = "${weather.humidity}%"
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        WeatherCloudCard(
                            title = "Ciśnienie",
                            value = "${weather.pressure} hPa"
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        WeatherCloudCard(
                            title = "Wiatr",
                            value = "${weather.windSpeed.roundToInt()} km/h"
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )
                    }

                    // BŁĄD PIERWSZEGO ZAPYTANIA

                    is WeatherUiState.Error -> {

                        Spacer(
                            modifier = Modifier.height(30.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = uiState.message,
                                    fontSize = 18.sp,
                                    color = Color(0xFF124477),
                                    textAlign = TextAlign.Center
                                )

                                Spacer(
                                    modifier = Modifier.height(20.dp)
                                )

                                Button(
                                    onClick = onRetry,
                                    enabled = isOnline,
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

                    // HTTP 404

                    is WeatherUiState.CityNotFound -> {
                        Unit
                    }
                }
            }
        }
    }
}


// Formatowanie czasu ostatniej aktualizacji

private fun formatUpdateTime(timestamp: Long): String {

    val formatter = SimpleDateFormat(
        "HH:mm",
        Locale.getDefault()
    )

    return formatter.format(Date(timestamp))
}
