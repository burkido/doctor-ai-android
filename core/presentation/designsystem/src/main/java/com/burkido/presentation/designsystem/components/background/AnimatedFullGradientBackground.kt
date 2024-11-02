package com.burkido.presentation.designsystem.components.background

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun Pulsating(
    modifier: Modifier = Modifier,
    topColor: Color = Color(0xFFDCF1DD),
    midColor: Color = Color(0xFF6DEE89),
    bottomColor: Color = Color(0xFF37D339),
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "pulsating")
    val animatedTopColor by transition.animateColor(
        initialValue = topColor,
        targetValue = midColor,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = ""
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .simpleGradient(
                animatedTopColor, animatedTopColor.copy(alpha = 0.8f), bottomColor
            )
    ) {
        content()
    }
}

@Preview
@PreviewLightDark
@Composable
private fun PulsatingPreview() {
    MedicineAITheme {
        Pulsating(
            topColor = MaterialTheme.colorScheme.primaryContainer,
            midColor = MaterialTheme.colorScheme.background,
            bottomColor = MaterialTheme.colorScheme.primaryContainer
        ) {

        }
    }
}