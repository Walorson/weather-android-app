package com.example.weather_android_app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity

@Composable
fun WeatherScreen(activity: ComponentActivity) {

    val context = LocalContext.current
    var city by rememberSaveable {
        mutableStateOf(
            WeatherPreferences.getLastCity(context)
        )
    }
    var errorMessage by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val weatherLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK) {

            val invalidCity = result.data?.getStringExtra(
                WeatherDetailsActivity.EXTRA_CITY_NOT_FOUND
            )

            if (invalidCity != null) {
                errorMessage = "Nie znaleziono miasta $invalidCity"
            }
        }
    }

    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF64B5F6),
                        Color(0xFFBBDEFB),
                        Color(0xFFEAF7FF)
                    )
                )
            )
    ) {

        // Animowane chmury w tle
        AnimatedClouds(
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(30.dp))

            // Ikona chmury
            Canvas(
                modifier = Modifier.size(88.dp, 52.dp)
            ) {
                drawCloud(0f, 0f, size.width)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tytuł aplikacji
            Text(
                text = "Aktualna Pogoda",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF124477)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Karta z formularzem
            Card(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xF5FFFFFF)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(
                        text = "Miasto",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1565C0)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pole do wpisania miasta

                    OutlinedTextField(
                        value = city,

                        onValueChange = {
                            city = it
                            errorMessage = null
                        },

                        placeholder = {
                            Text("Wpisz nazwę miasta")
                        },

                        isError = errorMessage != null,

                        supportingText = {
                            errorMessage?.let { message ->
                                Text(
                                    text = message,
                                    color = Color(0xFFB3261E),
                                    fontSize = 12.sp
                                )
                            }
                        },

                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1976D2),
                            unfocusedBorderColor = Color(0xFF90CAF9),
                            errorBorderColor = Color(0xFFB3261E),
                            errorSupportingTextColor = Color(0xFFB3261E)
                        )
                    )


                    Spacer(modifier = Modifier.height(20.dp))

                    // Przycisk sprawdzania pogody
                    Button(
                        onClick = {

                            errorMessage = null

                            focusManager.clearFocus()

                            val intent = Intent(
                                context,
                                WeatherDetailsActivity::class.java
                            )

                            intent.putExtra(
                                WeatherDetailsActivity.EXTRA_CITY,
                                city.trim()
                            )

                            weatherLauncher.launch(intent)
                        },
                        enabled = city.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1976D2),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Sprawdź pogodę",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LocationWeatherButton(
                        activity = activity,

                        onLocationReceived = { latitude, longitude ->

                            focusManager.clearFocus()

                            val intent = Intent(
                                activity,
                                WeatherDetailsActivity::class.java
                            ).apply {

                                putExtra(
                                    WeatherDetailsActivity.EXTRA_LATITUDE,
                                    latitude
                                )

                                putExtra(
                                    WeatherDetailsActivity.EXTRA_LONGITUDE,
                                    longitude
                                )
                            }

                            weatherLauncher.launch(intent)
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    NotificationPermissionButton(activity = activity)
                }
            }
        }
    }
}