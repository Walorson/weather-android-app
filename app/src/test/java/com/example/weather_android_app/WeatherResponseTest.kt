package com.example.weather_android_app

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherResponseTest {

    // Odczyt odpowiedzi z zasobów testowych
    private fun readResponse(): String {

        val inputStream = requireNotNull(
            javaClass.getResourceAsStream(
                "/weather_response.json"
            )
        ) {
            "Nie znaleziono pliku weather_response.json"
        }

        return inputStream
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
    }

    // TEST 1 - poprawna deserializacja odpowiedzi
    @Test
    fun deserializeWeatherResponse() {

        // Arrange
        val json = readResponse()

        // Act
        val response = WeatherJson.instance
            .decodeFromString<WeatherResponse>(json)

        // Assert - miasto
        assertEquals("Warszawa", response.city)

        // Warunki pogodowe
        assertEquals(1, response.weather.size)

        val condition = response.weather.first()

        assertEquals(800, condition.id)

        assertEquals(
            "bezchmurnie",
            condition.description
        )

        assertEquals("01d", condition.icon)

        // TemperaturaF
        assertEquals(
            0.13,
            response.main.temperature,
            0.0001
        )

        // Temperatura odczuwalna
        assertEquals(
            -3.42,
            response.main.feelsLike,
            0.0001
        )

        // Wilgotność
        assertEquals(77, response.main.humidity)

        // Ciśnienie
        assertEquals(1025, response.main.pressure)

        // Prędkość wiatru w m/s
        assertEquals(
            3.09,
            response.wind.speed,
            0.0001
        )
    }

    // TEST 2 - odpowiedź z dodatkowym polem
    @Test
    fun deserializeResponseWithUnknownField() {

        // Arrange
        val json = readResponse()

        val originalJson = WeatherJson.instance
            .parseToJsonElement(json)
            .jsonObject

        // Dodanie nieznanego pola
        val modifiedJson = JsonObject(
            originalJson + (
                    "unknown_test_field" to
                            JsonPrimitive("Dodatkowa informacja")
                    )
        )

        // Act
        val originalResponse = WeatherJson.instance
            .decodeFromString<WeatherResponse>(json)

        val modifiedResponse = WeatherJson.instance
            .decodeFromString<WeatherResponse>(
                modifiedJson.toString()
            )

        // Assert
        assertEquals(
            originalResponse,
            modifiedResponse
        )
    }
}