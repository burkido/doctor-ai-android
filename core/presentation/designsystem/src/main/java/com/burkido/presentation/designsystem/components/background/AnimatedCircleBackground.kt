package com.burkido.presentation.designsystem.components.background

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import kotlinx.coroutines.launch

@Composable
fun AnimatedGreenGeometricWaveBackground(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.roundToPx() }
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.roundToPx() }

    // Define the color variables
    val backgroundGradientColors = listOf(
        Color(0xFF43A047),  // Deep green
        Color(0xFF66BB6A),  // Medium green
        Color.Transparent   // Transparent to fade out
    )

    val circle1Color = Color(0xFF81C784).copy(alpha = 0.6f)  // Light green with some transparency
    val circle2Color = Color(0xFFA5D6A7).copy(alpha = 0.4f)  // Lighter green with more transparency

    // Animatable for the X and Y offset of the first circle
    val circle1X = remember { Animatable(initialValue = screenWidthPx / 3f) }
    val circle1Y = remember { Animatable(initialValue = screenHeightPx / 3f) }

    // Animatable for the X and Y offset of the second circle
    val circle2X = remember { Animatable(initialValue = screenWidthPx / 1.5f) }
    val circle2Y = remember { Animatable(initialValue = screenHeightPx / 2f) }

    // LaunchedEffect to start animation
    LaunchedEffect(Unit) {
        launch {
            // Animate first circle to move diagonally
            circle1X.animateTo(
                targetValue = screenWidthPx / 2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 5000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
        launch {
            circle1Y.animateTo(
                targetValue = screenHeightPx / 2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 5000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }

        launch {
            // Animate second circle to move diagonally
            circle2X.animateTo(
                targetValue = screenWidthPx / 2.5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
        launch {
            circle2Y.animateTo(
                targetValue = screenHeightPx / 3f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Background gradient in green tones
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = backgroundGradientColors, // Use gradient colors from variable
                        center = Offset(x = screenWidthPx / 2f, y = screenHeightPx / 3f),
                        radius = screenHeightPx.toFloat()
                    )
                )
        )

        // Circular shapes with animated movement
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 4
            drawCircle(
                color = circle1Color, // Use circle color from variable
                radius = radius,
                center = Offset(
                    circle1X.value,
                    circle1Y.value
                ) // Animated position for the first circle
            )
            drawCircle(
                color = circle2Color, // Use circle color from variable
                radius = radius * 1.5f,
                center = Offset(
                    circle2X.value,
                    circle2Y.value
                ) // Animated position for the second circle
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}


@PreviewLightDark
@Composable
fun GeometricWaveBackgroundPreview() {
    MedicineAITheme {
        AnimatedGreenGeometricWaveBackground {
        }
    }
}