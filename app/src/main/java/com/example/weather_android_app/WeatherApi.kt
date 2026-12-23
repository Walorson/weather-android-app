
package com.example.weather_android_app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import java.io.IOException

class WeatherApiException(
    message: String,
    val responseCode: Int
) : IOException(message)

object WeatherApi {

    private val API_KEY = BuildConfig.OPENWEATHER_API_KEY

    suspend fun getWeather(
        city: String,
        latitude: Double? = null,
        longitude: Double? = null
    ): WeatherData =
        withContext(Dispatchers.IO) {

            val useLocation =
                latitude != null && longitude != null

            val response = RetrofitClient.weatherService
                .getWeather(

                    city = if (useLocation) {
                        null
                    } else {
                        city.trim()
                    },

                    apiKey = API_KEY,

                    latitude = if (useLocation) latitude else null,

                    longitude = if (useLocation) longitude else null
                )

            if (!response.isSuccessful) {

                val responseCode = response.code()

                response.errorBody()?.close()

                val errorMessage = when (responseCode) {

                    401 -> "Nieprawidłowy lub nieaktywny klucz API."

                    404 -> "Nie znaleziono podanego miasta."

                    429 -> "Przekroczono limit zapytań API."

                    else -> "Błąd serwera: HTTP $responseCode"
                }

                throw WeatherApiException(
                    errorMessage,
                    responseCode
                )
            }

            val body = response.body()
                ?: throw SerializationException(
                    "Pusta odpowiedź serwera."
                )

            val condition = body.weather.firstOrNull()
                ?: throw SerializationException(
                    "Brak warunków pogodowych."
                )

            WeatherData(

                city = body.city,

                description = condition.description
                    .replaceFirstChar { it.uppercase() },

                temperature = body.main.temperature,

                feelsLike = body.main.feelsLike,

                humidity = body.main.humidity,

                pressure = body.main.pressure,

                windSpeed = body.wind.speed * 3.6,

                icon = condition.icon,

                conditionId = condition.id
            )
        }
}