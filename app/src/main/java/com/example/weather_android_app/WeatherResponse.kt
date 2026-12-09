
package com.example.weather_android_app

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class WeatherResponse(

    @SerialName("name")
    val city: String,

    val weather: List<WeatherCondition>,

    val main: WeatherMain,

    val wind: WeatherWind
)

@Serializable
data class WeatherCondition(

    val id: Int,

    val description: String,

    val icon: String
)

@Serializable
data class WeatherMain(

    @SerialName("temp")
    val temperature: Double,

    @SerialName("feels_like")
    val feelsLike: Double,

    val pressure: Int,

    val humidity: Int
)

@Serializable
data class WeatherWind(

    val speed: Double
)
