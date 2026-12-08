
package com.example.weather_android_app

import android.content.Context

object WeatherPreferences {

    private const val PREFS_NAME = "weather_preferences"
    private const val KEY_LAST_CITY = "last_city"

    // Zapisanie ostatniego poprawnego miasta
    fun saveCity(context: Context, city: String) {

        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        preferences.edit()
            .putString(KEY_LAST_CITY, city)
            .apply()
    }

    // Odczytanie zapisanego miasta
    fun getLastCity(context: Context): String {

        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        return preferences.getString(KEY_LAST_CITY, "")
            .orEmpty()
    }
}
