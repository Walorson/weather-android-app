package com.example.weather_android_app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

object WeatherNotifications {

    private const val CHANNEL_ID = "weather_changes"

    private const val CHANNEL_NAME = "Zmiany pogody"

    private const val NOTIFICATION_ID = 1001

    // Tworzenie kanału powiadomień
    fun createChannel(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {

                description =
                    "Powiadomienia o zmianach warunków pogodowych"
            }

            val manager = context.getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    // Sprawdzenie uprawnień
    fun canSendNotifications(context: Context): Boolean {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            val permission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )

            if (permission != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }

        if (!NotificationManagerCompat
                .from(context)
                .areNotificationsEnabled()
        ) {
            return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val manager = context.getSystemService(
                NotificationManager::class.java
            )

            val channel = manager.getNotificationChannel(
                CHANNEL_ID
            ) ?: return false

            if (channel.importance ==
                NotificationManager.IMPORTANCE_NONE
            ) {
                return false
            }
        }

        return true
    }

    // Powiadomienie o zmianie pogody
    fun showWeatherChange(
        context: Context,
        oldWeather: WeatherData,
        newWeather: WeatherData
    ) {

        // Brak zgody nie wpływa na działanie aplikacji
        if (!canSendNotifications(context)) return

        // Zabezpieczenie przed powiadomieniem bez zmiany
        if (!WeatherChangeDetector.hasSignificantChange(
                oldWeather,
                newWeather
            )
        ) {
            return
        }

        // Intent otwierający aplikację
        val intent = Intent(
            context,
            MainActivity::class.java
        ).apply {

            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val message =
            "${oldWeather.description} → ${newWeather.description}\n" +
                    "Temperatura: ${oldWeather.temperature.roundToInt()}°C → " +
                    "${newWeather.temperature.roundToInt()}°C"

        // Budowanie powiadomienia
        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_weather_notification)

            .setContentTitle(
                "Zmiana pogody – ${newWeather.city}"
            )

            .setContentText(message)

            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )

            .setPriority(NotificationCompat.PRIORITY_HIGH)

            .setDefaults(NotificationCompat.DEFAULT_ALL)

            .setCategory(NotificationCompat.CATEGORY_STATUS)

            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)

            .setAutoCancel(true)

            // Kliknięcie całego powiadomienia
            .setContentIntent(pendingIntent)

            // Osobna akcja powiadomienia
            .addAction(
                R.drawable.ic_weather_notification,
                "Otwórz aplikację",
                pendingIntent
            )

            .build()

        // Ponowne sprawdzenie uprawnienia
        if (Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        try {

            NotificationManagerCompat
                .from(context)
                .notify(NOTIFICATION_ID, notification)

        } catch (e: SecurityException) {

            Log.w(
                "WeatherNotifications",
                "Brak uprawnienia do powiadomień",
                e
            )
        }
    }
}