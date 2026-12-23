package com.example.weather_android_app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NotificationPermissionButton() {

    val context = LocalContext.current

    fun openNotificationSettings() {

        val intent = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {

            Intent(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS
            ).apply {

                putExtra(
                    Settings.EXTRA_APP_PACKAGE,
                    context.packageName
                )
            }

        } else {

            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse(
                    "package:${context.packageName}"
                )
            )
        }

        context.startActivity(intent)
    }

    // Osobny launcher uprawnienia do powiadomień
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                Toast.makeText(
                    context,
                    "Powiadomienia zostały włączone.",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                Toast.makeText(
                    context,
                    "Powiadomienia pozostają wyłączone.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        OutlinedButton(

            onClick = {

                when {

                    WeatherNotifications
                        .canSendNotifications(context) -> {

                        Toast.makeText(
                            context,
                            "Powiadomienia są już włączone.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    Build.VERSION.SDK_INT >=
                            Build.VERSION_CODES.TIRAMISU -> {

                        permissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }

                    else -> {

                        openNotificationSettings()
                    }
                }
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),

            shape = RoundedCornerShape(16.dp),

            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFF1976D2)
            )

        ) {

            Text(
                text = "Włącz powiadomienia",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        TextButton(
            onClick = {
                openNotificationSettings()
            }
        ) {

            Text("Ustawienia powiadomień")
        }
    }
}