
package com.example.weather_android_app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WeatherCloudCard(
    title: String,
    value: String
) {

    Box(
        modifier = Modifier
            .widthIn(max = 400.dp)
            .fillMaxWidth()
            .heightIn(min = 135.dp),
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.matchParentSize()
        ) {

            val w = size.width
            val h = size.height

            // Naturalny kształt chmury
            val cloudPath = Path().apply {

                moveTo(w * 0.14f, h * 0.89f)

                // Lewa strona chmury
                cubicTo(
                    w * 0.05f, h * 0.89f,
                    w * 0.02f, h * 0.76f,
                    w * 0.02f, h * 0.62f
                )

                cubicTo(
                    w * 0.02f, h * 0.47f,
                    w * 0.08f, h * 0.35f,
                    w * 0.15f, h * 0.35f
                )

                // Pierwsze wybrzuszenie
                cubicTo(
                    w * 0.17f, h * 0.16f,
                    w * 0.25f, h * 0.10f,
                    w * 0.32f, h * 0.15f
                )

                cubicTo(
                    w * 0.37f, h * 0.17f,
                    w * 0.40f, h * 0.21f,
                    w * 0.42f, h * 0.28f
                )

                // Główna część chmury
                cubicTo(
                    w * 0.46f, h * 0.02f,
                    w * 0.57f, h * 0.01f,
                    w * 0.64f, h * 0.12f
                )

                cubicTo(
                    w * 0.70f, h * 0.19f,
                    w * 0.72f, h * 0.29f,
                    w * 0.73f, h * 0.35f
                )

                // Prawa część chmury
                cubicTo(
                    w * 0.81f, h * 0.24f,
                    w * 0.89f, h * 0.33f,
                    w * 0.91f, h * 0.46f
                )

                cubicTo(
                    w * 0.97f, h * 0.48f,
                    w * 0.99f, h * 0.60f,
                    w * 0.975f, h * 0.73f
                )

                cubicTo(
                    w * 0.96f, h * 0.85f,
                    w * 0.91f, h * 0.89f,
                    w * 0.83f, h * 0.89f
                )

                close()
            }

            // Miękki cień pod chmurą
            translate(top = 4.dp.toPx()) {

                for (i in 6 downTo 1) {

                    drawPath(
                        path = cloudPath,
                        color = Color(0xFF174E80)
                            .copy(alpha = 0.018f),
                        style = Stroke(
                            width = (i * 2).dp.toPx(),
                            join = StrokeJoin.Round
                        )
                    )
                }

                drawPath(
                    path = cloudPath,
                    color = Color(0xFF174E80)
                        .copy(alpha = 0.10f)
                )
            }

            // Wypełnienie chmury delikatnym gradientem
            drawPath(
                path = cloudPath,
                brush = Brush.verticalGradient(
                    0.0f to Color.White,
                    0.65f to Color.White,
                    1.0f to Color(0xFFEAF4FF)
                )
            )
        }

        // Zawartość chmury
        Column(
            modifier = Modifier.padding(
                start = 24.dp,
                end = 24.dp,
                top = 36.dp,
                bottom = 22.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF427BA9)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF124477)
            )
        }
    }
}