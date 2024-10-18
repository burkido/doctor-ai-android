package com.burkido.presentation.designsystem.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.MedicineAITheme
import kotlin.math.sin

@Composable
private fun Pulsating() {
    val transition = rememberInfiniteTransition(label = "pulsating")
    val gradientColors = transition.animateColor(
        initialValue = Color(0xFFDCF1DD),
        targetValue = Color(0xFF6DEE89),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = ""
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .simpleGradient(
                gradientColors.value, gradientColors.value.copy(alpha = 0.7f), Color(0xFF37D339)
            )
    )
}

@Preview
@Composable
private fun PulsatingPreview() {
    MedicineAITheme {
        Pulsating()
    }
}