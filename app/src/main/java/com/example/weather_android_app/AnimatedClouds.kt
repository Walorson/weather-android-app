package com.example.weather_android_app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.weather_android_app.drawCloud

@Composable
fun AnimatedClouds(modifier: Modifier = Modifier) {

    val transition = rememberInfiniteTransition(
        label = "CloudAnimation"
    )

    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 45000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "CloudMovement"
    )

    Canvas(
        modifier = modifier.alpha(0.75f)
    ) {

        val screenWidth = size.width
        val screenHeight = size.height

        for (i in 0 until 5) {

            val cloudWidth = (
                    screenWidth * (0.32f + i * 0.04f)
                    ).coerceAtMost(220.dp.toPx())

            val phase = (progress + i * 0.23f) % 1f

            val x = -cloudWidth +
                    phase * (screenWidth + cloudWidth)

            val y = screenHeight * (0.08f + i * 0.19f)

            drawCloud(x, y, cloudWidth)
        }
    }
}


// RYSOWANIE POJEDYNCZEJ CHMURY

fun DrawScope.drawCloud(
    x: Float,
    y: Float,
    width: Float
) {

    drawOval(
        color = Color.White,
        topLeft = Offset(
            x,
            y + width * 0.28f
        ),
        size = Size(
            width,
            width * 0.28f
        )
    )

    drawCircle(
        color = Color.White,
        radius = width * 0.19f,
        center = Offset(
            x + width * 0.23f,
            y + width * 0.28f
        )
    )

    drawCircle(
        color = Color.White,
        radius = width * 0.24f,
        center = Offset(
            x + width * 0.49f,
            y + width * 0.24f
        )
    )

    drawCircle(
        color = Color.White,
        radius = width * 0.18f,
        center = Offset(
            x + width * 0.77f,
            y + width * 0.30f
        )
    )
}