
package com.example.weather_android_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import android.content.Intent

class WeatherDetailsActivity : ComponentActivity() {

    companion object {
        const val EXTRA_CITY = "city"
        const val EXTRA_CITY_NOT_FOUND = "city_not_found"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Odebranie nazwy miasta z Intent
        val city = intent.getStringExtra(EXTRA_CITY)
            .orEmpty()
            .ifBlank { "Nieznane miasto" }

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF1976D2),
                    surface = Color.White
                )
            ) {
                WeatherDetailsScreen(
                    city = city,
                    onCityNotFound = { invalidCity ->

                        val resultIntent = Intent().apply {
                            putExtra(EXTRA_CITY_NOT_FOUND, invalidCity)
                        }

                        setResult(RESULT_OK, resultIntent)

                        finish()
                    }
                )
            }
        }
    }
}