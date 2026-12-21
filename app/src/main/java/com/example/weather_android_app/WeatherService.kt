package com.example.weather_android_app

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherService {

    @GET("data/2.5/weather")
    suspend fun getWeather(

        @Query("q")
        city: String? = null,

        @Query("appid")
        apiKey: String,

        @Query("units")
        units: String = "metric",

        @Query("lang")
        language: String = "pl",

        @Query("lat")
        latitude: Double? = null,

        @Query("lon")
        longitude: Double? = null

    ): Response<WeatherResponse>
}