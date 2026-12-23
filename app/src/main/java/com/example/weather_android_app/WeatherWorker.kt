package com.example.weather_android_app

import android.content.Context
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import java.io.IOException

class WeatherWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private suspend fun isAppVisible(): Boolean {

        return withContext(Dispatchers.Main.immediate) {

            ProcessLifecycleOwner.get()
                .lifecycle.currentState
                .isAtLeast(Lifecycle.State.STARTED)
        }
    }

    override suspend fun doWork(): Result {

        val context = applicationContext

        WeatherNotifications.createChannel(context)

        // Brak zgody lub wyłączone powiadomienia
        if (!WeatherBackground.isEnabled(context) ||
            !WeatherNotifications.canSendNotifications(context)
        ) {

            WeatherBackground.sync(context)

            return Result.success()
        }

        // Gdy aplikacja jest otwarta,
        // odświeżaniem zajmuje się ViewModel
        if (isAppVisible()) {

            return Result.success()
        }

        val city = WeatherPreferences.getLastCity(context)

        if (city.isBlank()) {

            WeatherBackground.sync(context)

            return Result.success()
        }

        // Dodatkowe sprawdzenie dostępu do Internetu
        if (!NetworkMonitor(context).isConnected()) {

            return Result.success()
        }

        // Blokada zapytań częstszych niż co 15 minut
        if (!WeatherBackground.reserveAttempt(context)) {

            return Result.success()
        }

        return try {

            Log.d(
                "WeatherWorker",
                "Pobieranie pogody w tle: $city"
            )

            val weather = WeatherApi.getWeather(city)

            // Ponowne sprawdzenie zgody po zapytaniu
            if (!WeatherBackground.isEnabled(context) ||
                !WeatherNotifications.canSendNotifications(context)
            ) {

                WeatherBackground.sync(context)

                return Result.success()
            }

            // Jeśli użytkownik właśnie otworzył aplikację,
            // aktualizacją zajmie się ViewModel
            if (isAppVisible()) {

                return Result.success()
            }

            // Porównanie i zapis pogody
            WeatherAlertStore.record(
                context,
                city,
                weather
            )

            Log.d(
                "WeatherWorker",
                "Pogoda została sprawdzona"
            )

            Result.success()

        } catch (e: IOException) {

            Log.w(
                "WeatherWorker",
                "Nie udało się pobrać pogody"
            )

            Result.success()

        } catch (e: SerializationException) {

            Log.w(
                "WeatherWorker",
                "Błąd deserializacji odpowiedzi"
            )

            Result.success()
        }
    }
}