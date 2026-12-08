
package com.example.weather_android_app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.io.IOException

class WeatherApiException(message: String) : IOException(message)

object WeatherApi {

    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/weather"
    private val API_KEY = BuildConfig.OPENWEATHER_API_KEY

    suspend fun getWeather(city: String): WeatherData =
        withContext(Dispatchers.IO) {

            // Obsługa spacji i polskich znaków
            val encodedCity = URLEncoder.encode(city, "UTF-8")

            val url = URL(
                "$BASE_URL?q=$encodedCity" +
                        "&appid=$API_KEY" +
                        "&units=metric" +
                        "&lang=pl"
            )

            val connection =
                url.openConnection() as HttpURLConnection

            try {

                connection.requestMethod = "GET"

                // Maksymalny czas oczekiwania na połączenie
                connection.connectTimeout = 10000

                // Maksymalny czas oczekiwania na dane
                connection.readTimeout = 10000

                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                // Wykonanie zapytania
                connection.connect()

                val responseCode = connection.responseCode

                if (responseCode != HttpURLConnection.HTTP_OK) {

                    val errorMessage = when (responseCode) {
                        401 -> "Nieprawidłowy lub nieaktywny klucz API."
                        404 -> "Nie znaleziono podanego miasta."
                        429 -> "Przekroczono limit zapytań API."
                        else -> "Błąd serwera: HTTP $responseCode"
                    }

                    throw WeatherApiException(errorMessage)
                }

                // Odczyt odpowiedzi serwera
                val response = connection.inputStream
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }

                // Zamiana tekstu na JSONObject
                val json = JSONObject(response)

                val main = json.getJSONObject("main")

                val weather = json
                    .getJSONArray("weather")
                    .getJSONObject(0)

                val wind = json.getJSONObject("wind")

                // Utworzenie obiektu z danymi pogodowymi
                WeatherData(
                    city = json.getString("name"),

                    description = weather
                        .getString("description")
                        .replaceFirstChar { it.uppercase() },

                    temperature = main.getDouble("temp"),
                    feelsLike = main.getDouble("feels_like"),
                    humidity = main.getInt("humidity"),
                    pressure = main.getInt("pressure"),
                    // Zamiana m/s na km/h
                    windSpeed = wind.getDouble("speed") * 3.6
                )

            } finally {
                connection.disconnect()
            }
        }
}
