package com.example.weather_android_app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WeatherDetailsScreen(city: String) {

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

        // Istniejące animowane chmury
        AnimatedClouds(
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            // Nazwa miasta
            Text(
                text = city,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF124477),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Warunek pogodowy
            Text(
                text = "Zachmurzenie małe",
                fontSize = 20.sp,
                color = Color(0xFF1565C0),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Aktualna temperatura
            Text(
                text = "21°C",
                fontSize = 76.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF124477)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Bloczek - temperatura odczuwalna
            WeatherCloudCard(
                title = "Odczuwalna",
                value = "19°C"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bloczek - wilgotność
            WeatherCloudCard(
                title = "Wilgotność",
                value = "65%"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bloczek - ciśnienie
            WeatherCloudCard(
                title = "Ciśnienie",
                value = "1015 hPa"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bloczek - wiatr
            WeatherCloudCard(
                title = "Wiatr",
                value = "12 km/h"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}