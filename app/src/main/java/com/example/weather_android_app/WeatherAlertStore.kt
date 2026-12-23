package com.example.weather_android_app

import android.content.Context

object WeatherAlertStore {

    private const val PREFS_NAME = "weather_alert_data"

    private const val KEY_CITY = "city"
    private const val KEY_CONDITION = "condition_id"
    private const val KEY_TEMPERATURE = "temperature"
    private const val KEY_DESCRIPTION = "description"

    @Synchronized
    fun record(
        context: Context,
        requestedCity: String,
        weather: WeatherData
    ) {

        // Ignorowanie odpowiedzi dotyczącej
        // wcześniej monitorowanego miasta
        if (WeatherPreferences.getLastCity(context) != requestedCity) {
            return
        }

        val preferences = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val previousCity = preferences.getString(
            KEY_CITY,
            null
        )

        val oldWeather = if (
            previousCity == requestedCity &&
            preferences.contains(KEY_CONDITION) &&
            preferences.contains(KEY_TEMPERATURE)
        ) {

            weather.copy(

                conditionId = preferences.getInt(
                    KEY_CONDITION,
                    weather.conditionId
                ),

                temperature = Double.fromBits(
                    preferences.getLong(
                        KEY_TEMPERATURE,
                        weather.temperature.toBits()
                    )
                ),

                description = preferences.getString(
                    KEY_DESCRIPTION,
                    weather.description
                ) ?: weather.description
            )

        } else {
            null
        }

        val alertsEnabled =
            WeatherBackground.isEnabled(context) &&
                    WeatherNotifications.canSendNotifications(context)

        val significantChange = oldWeather != null &&
                WeatherChangeDetector.hasSignificantChange(
                    oldWeather,
                    weather
                )

        // Zapis pierwszego pomiaru lub nowej wartości
        // odniesienia po zauważalnej zmianie
        if (oldWeather == null ||
            significantChange ||
            !alertsEnabled
        ) {

            preferences.edit()

                .putString(KEY_CITY, requestedCity)

                .putInt(
                    KEY_CONDITION,
                    weather.conditionId
                )

                .putLong(
                    KEY_TEMPERATURE,
                    weather.temperature.toBits()
                )

                .putString(
                    KEY_DESCRIPTION,
                    weather.description
                )

                .apply()
        }

        // Powiadomienie tylko przy zauważalnej zmianie
        if (alertsEnabled &&
            significantChange &&
            oldWeather != null
        ) {

            WeatherNotifications.showWeatherChange(
                context,
                oldWeather,
                weather
            )
        }
    }
}