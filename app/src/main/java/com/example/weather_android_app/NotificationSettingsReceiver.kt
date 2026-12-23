package com.example.weather_android_app

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.concurrent.Executor

class NotificationSettingsReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        when (intent.action) {

            NotificationManager.ACTION_APP_BLOCK_STATE_CHANGED,

            NotificationManager
                .ACTION_NOTIFICATION_CHANNEL_BLOCK_STATE_CHANGED -> {

                val pendingResult = goAsync()

                try {

                    val operation = WeatherBackground.sync(
                        context.applicationContext
                    )

                    operation.result.addListener(
                        { pendingResult.finish() },
                        Executor { command -> command.run() }
                    )

                } catch (e: RuntimeException) {

                    pendingResult.finish()
                }
            }
        }
    }
}