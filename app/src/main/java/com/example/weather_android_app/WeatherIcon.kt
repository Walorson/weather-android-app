
package com.example.weather_android_app

import android.util.Log
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun WeatherIcon(
    icon: String,
    description: String,
    modifier: Modifier = Modifier
) {

    val iconUrl =
        "https://openweathermap.org/img/wn/${icon}@4x.png"

    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(iconUrl)
            .crossfade(true)
            .build(),

        contentDescription = "Warunki pogodowe: $description",

        modifier = modifier.size(110.dp),

        contentScale = ContentScale.Fit,

        onLoading = {
            Log.d("WeatherIcon", "Pobieranie: $iconUrl")
        },

        onSuccess = {
            Log.d("WeatherIcon", "Poprawnie wczytano ikonę: $icon")
        },

        onError = { state ->
            Log.e(
                "WeatherIcon",
                "Nie udało się wczytać ikony: $iconUrl",
                state.result.throwable
            )
        }
    )
}