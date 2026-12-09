
package com.example.weather_android_app

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL =
        "https://api.openweathermap.org/"

    // Konfiguracja kotlinx.serialization
    private val json = Json {
        ignoreUnknownKeys = true
    }

    // Konfiguracja klienta HTTP
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // Instancja Retrofit
    private val retrofit: Retrofit by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    // Udostępnienie interfejsu API
    val weatherService: WeatherService by lazy {

        retrofit.create(WeatherService::class.java)
    }
}
