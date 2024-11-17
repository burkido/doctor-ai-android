package com.burkido.home.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun AnimatedOrbWithWavesInside() {
    val infiniteTransition = rememberInfiniteTransition(label = "infiniteTransition")

    val wave1Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "wave1Offset"
    )
    val wave2Offset by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "wave2Offset"
    )

    Box(
        modifier = Modifier
            .size(200.dp)
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(200.dp)) {
            val gradientBrush = Brush.radialGradient(
                colors = listOf(Color.Cyan, Color.Blue, Color.Black),
                center = center,
                radius = size.minDimension / 2
            )

            drawIntoCanvas { canvas ->
                val circlePath = Path().apply {
                    addOval(Rect(Offset.Zero, size))
                }

                canvas.saveLayer(Rect(Offset.Zero, size), Paint())
                canvas.clipPath(circlePath, ClipOp.Intersect)

                drawCircle(
                    brush = gradientBrush,
                    radius = size.minDimension / 2
                )

                val waveHeight1 = 30f
                val waveHeight2 = 40f
                val waveWidth = size.width / 3

                val wavePath1 = Path().apply {
                    moveTo(0f, size.height / 2)
                    for (i in 0..size.width.toInt() step waveWidth.toInt()) {
                        quadraticTo(
                            i + waveWidth / 2 + wave1Offset % size.width,
                            size.height / 2 - waveHeight1,
                            i + waveWidth + wave1Offset % size.width,
                            size.height / 2
                        )
                    }
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }

                val wavePath2 = Path().apply {
                    moveTo(0f, size.height / 2)
                    for (i in 0..size.width.toInt() step waveWidth.toInt()) {
                        quadraticTo(
                            i + waveWidth / 2 + wave2Offset % size.width,
                            size.height / 2 + waveHeight2,
                            i + waveWidth + wave2Offset % size.width,
                            size.height / 2
                        )
                    }
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }

                drawPath(
                    path = wavePath1,
                    color = Color.White.copy(alpha = 0.3f)
                )
                drawPath(
                    path = wavePath2,
                    color = Color.Cyan.copy(alpha = 0.3f)
                )
            }
        }

        Text(
            text = "AI Orb",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}


@Preview
@Composable
private fun AnimatedOrbWithWavesInsidePreview() {
    MedicineAITheme {
        AnimatedOrbWithWavesInside()
    }
}