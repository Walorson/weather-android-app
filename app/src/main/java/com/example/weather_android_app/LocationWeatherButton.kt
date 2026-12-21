package com.example.weather_android_app

import android.annotation.SuppressLint
import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

@SuppressLint("MissingPermission")
@Composable
fun LocationWeatherButton(
    activity: Activity,
    onLocationReceived: (Double, Double) -> Unit
) {

    var showRationale by rememberSaveable {
        mutableStateOf(false)
    }

    var locationRequest by remember {
        mutableStateOf<CancellationTokenSource?>(null)
    }

    val isLocating = locationRequest != null

    val locationClient = remember(activity) {
        LocationServices
            .getFusedLocationProviderClient(activity)
    }

    // Anulowanie pobierania lokalizacji po ukryciu ekranu
    DisposableEffect(activity) {

        val lifecycle =
            (activity as LifecycleOwner).lifecycle

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_STOP) {

                locationRequest?.cancel()
                locationRequest = null
            }
        }

        lifecycle.addObserver(observer)

        onDispose {

            lifecycle.removeObserver(observer)

            locationRequest?.cancel()
            locationRequest = null
        }
    }

    // Pobranie lokalizacji
    fun getLocation() {

        if (!LocationPermissions.hasLocationPermission(activity)) {
            return
        }

        if (locationRequest != null) return

        val tokenSource = CancellationTokenSource()

        locationRequest = tokenSource

        val priority = if (
            LocationPermissions.hasFineLocation(activity)
        ) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        try {

            locationClient.getCurrentLocation(
                priority,
                tokenSource.token
            ).addOnCompleteListener { task ->

                // Ignorowanie anulowanego zapytania
                if (locationRequest === tokenSource) {

                    locationRequest = null

                    if (task.isSuccessful &&
                        task.result != null &&
                        LocationPermissions.hasLocationPermission(activity)
                    ) {

                        val location = task.result

                        onLocationReceived(
                            location.latitude,
                            location.longitude
                        )

                    } else {

                        Toast.makeText(
                            activity,
                            "Nie udało się pobrać lokalizacji. " +
                                    "Sprawdź, czy lokalizacja jest włączona.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

        } catch (e: SecurityException) {

            locationRequest = null

            Toast.makeText(
                activity,
                "Brak uprawnienia do lokalizacji.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Systemowe okno uprawnień
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts
                .RequestMultiplePermissions()
        ) { result ->

            if (
                LocationPermissions.hasLocationPermission(activity)
            ) {

                // Użytkownik wyraził zgodę
                LocationPermissions.saveDenied(
                    activity,
                    false
                )

                getLocation()

            } else if (result.isNotEmpty()) {

                // Użytkownik odmówił
                LocationPermissions.saveDenied(
                    activity,
                    true
                )

                // Pozostajemy w MainActivity
            }
        }

    // Przycisk pogody według lokalizacji
    OutlinedButton(

        onClick = {

            when {

                // Uprawnienie już przyznane
                LocationPermissions
                    .hasLocationPermission(activity) -> {

                    LocationPermissions.saveDenied(
                        activity,
                        false
                    )

                    getLocation()
                }

                // Należy wyjaśnić potrzebę uprawnienia
                LocationPermissions
                    .shouldShowRationale(activity) -> {

                    showRationale = true
                }

                // Trwała odmowa
                LocationPermissions.wasDenied(activity) -> {

                    LocationPermissions
                        .openAppSettings(activity)
                }

                // Pierwsze zapytanie
                else -> {

                    permissionLauncher.launch(
                        LocationPermissions.permissions
                    )
                }
            }
        },

        enabled = !isLocating,

        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),

        shape = RoundedCornerShape(16.dp),

        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Color(0xFF1976D2)
        )

    ) {

        if (isLocating) {

            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = Color(0xFF1976D2)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text("Pobieranie lokalizacji...")

        } else {

            Text(
                text = "Pogoda w moim miejscu",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Text(
        text = "Po wyrażeniu zgody współrzędne zostaną " +
                "przesłane do OpenWeather w celu pobrania pogody.",
        fontSize = 12.sp,
        color = Color(0xFF427BA9),
        textAlign = TextAlign.Center
    )

    // Wyjaśnienie po pierwszej odmowie
    if (showRationale) {

        AlertDialog(

            onDismissRequest = {
                showRationale = false
            },

            title = {
                Text("Dostęp do lokalizacji")
            },

            text = {

                Text(
                    "Aplikacja potrzebuje dostępu do Twojego " +
                            "położenia, aby wyświetlić pogodę w miejscu, " +
                            "w którym aktualnie się znajdujesz.\n\n" +
                            "Wystarczy lokalizacja przybliżona. " +
                            "Nie pobieramy położenia w tle. " +
                            "Współrzędne przekazujemy do OpenWeather."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showRationale = false

                        permissionLauncher.launch(
                            LocationPermissions.permissions
                        )
                    }
                ) {
                    Text("Kontynuuj")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showRationale = false
                    }
                ) {
                    Text("Anuluj")
                }
            }
        )
    }
}