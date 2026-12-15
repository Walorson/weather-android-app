
package com.example.weather_android_app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OfflineBanner(
    hasWeatherData: Boolean
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            )
            .semantics {
                liveRegion = LiveRegionMode.Polite
            },

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF1F0)
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Brak połączenia z Internetem",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB3261E)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (hasWeatherData) {
                    "Wyświetlam ostatnio pobraną pogodę."
                } else {
                    "Oczekiwanie na połączenie z Internetem."
                },
                fontSize = 13.sp,
                color = Color(0xFF8C322D)
            )
        }
    }
}
