package com.example.weather_android_app

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.Operation
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WeatherBackground {

    const val WORK_NAME = "weather_periodic_refresh"

    private const val PREFS_NAME = "weather_background"

    private const val KEY_ENABLED = "enabled"

    private const val KEY_LAST_ATTEMPT = "last_attempt"

    private const val INTERVAL_MILLIS = 15 * 60 * 1000L

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

    // Czy użytkownik włączył powiadomienia?
    fun isEnabled(context: Context): Boolean {

        return preferences(context)
            .getBoolean(KEY_ENABLED, false)
    }

    // Włączanie lub wyłączanie pracy
    fun setEnabled(
        context: Context,
        enabled: Boolean
    ) {

        preferences(context).edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()

        sync(context)
    }

    // Synchronizacja pracy z ustawieniami użytkownika
    fun sync(context: Context): Operation {

        WeatherNotifications.createChannel(context)

        val workManager = WorkManager.getInstance(context)

        val city = WeatherPreferences.getLastCity(context)

        if (!isEnabled(context) ||
            !WeatherNotifications.canSendNotifications(context) ||
            city.isBlank()
        ) {

            return workManager.cancelUniqueWork(
                WORK_NAME
            )
        }

        val constraints = Constraints.Builder()

            .setRequiredNetworkType(
                NetworkType.CONNECTED
            )

            .build()

        val request =
            PeriodicWorkRequestBuilder<WeatherWorker>(
                15,
                TimeUnit.MINUTES
            )

                .setConstraints(constraints)

                .setInitialDelay(
                    15,
                    TimeUnit.MINUTES
                )

                .addTag(WORK_NAME)

                .build()

        return workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    // Dodatkowa blokada zbyt częstych zapytań w tle
    @Synchronized
    fun reserveAttempt(context: Context): Boolean {

        val now = System.currentTimeMillis()

        val lastAttempt = preferences(context)
            .getLong(KEY_LAST_ATTEMPT, 0L)

        val elapsed = now - lastAttempt

        if (lastAttempt != 0L &&
            elapsed in 0 until INTERVAL_MILLIS
        ) {
            return false
        }

        preferences(context).edit()
            .putLong(KEY_LAST_ATTEMPT, now)
            .apply()

        return true
    }
}