package com.example.weather_android_app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

@Composable
fun NotificationPermissionButton(
    activity: ComponentActivity
) {

    var enabled by remember {

        mutableStateOf(
            WeatherBackground.isEnabled(activity)
        )
    }

    var systemAllowed by remember {

        mutableStateOf(
            WeatherNotifications.canSendNotifications(activity)
        )
    }

    fun setEnabled(value: Boolean) {

        enabled = value

        WeatherBackground.setEnabled(
            activity,
            value
        )
    }

    fun openNotificationSettings() {

        val intent = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {

            Intent(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS
            ).apply {

                putExtra(
                    Settings.EXTRA_APP_PACKAGE,
                    activity.packageName
                )
            }

        } else {

            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${activity.packageName}")
            )
        }

        activity.startActivity(intent)
    }

    // Osobne uprawnienie do powiadomień
    val permissionLauncher =
        rememberLauncherForActivityResult(

            ActivityResultContracts.RequestPermission()

        ) { granted ->

            systemAllowed =
                WeatherNotifications.canSendNotifications(activity)

            setEnabled(granted && systemAllowed)
        }

    // Sprawdzenie ustawień po powrocie do aplikacji
    DisposableEffect(activity) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_RESUME) {

                systemAllowed =
                    WeatherNotifications.canSendNotifications(
                        activity
                    )

                enabled = WeatherBackground.isEnabled(
                    activity
                )

                WeatherBackground.sync(activity)
            }
        }

        activity.lifecycle.addObserver(observer)

        onDispose {

            activity.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Powiadomienia pogodowe",
                    fontSize = 16.sp,
                    color = Color(0xFF124477)
                )
            }

            Switch(

                checked = enabled && systemAllowed,

                onCheckedChange = { checked ->

                    if (!checked) {

                        // Anulowanie zaplanowanej pracy
                        setEnabled(false)

                    } else if (
                        WeatherNotifications
                            .canSendNotifications(activity)
                    ) {

                        // Zaplanowanie pracy
                        setEnabled(true)

                    } else if (
                        Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            activity,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {

                        permissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )

                    } else {

                        openNotificationSettings()
                    }
                }
            )
        }

        if (enabled && !systemAllowed) {

            Text(
                text = "Powiadomienia są zablokowane w systemie.",
                fontSize = 12.sp,
                color = Color(0xFFB3261E)
            )

            TextButton(
                onClick = {
                    setEnabled(false)
                }
            ) {
                Text("Wyłącz monitorowanie pogody")
            }
        }

        TextButton(
            onClick = {
                openNotificationSettings()
            },
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        ) {

            Text("Ustawienia powiadomień")
        }
    }
}