package com.burkido.presentation.designsystem.components.background

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun SimpleGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .simpleGradient(
                MaterialTheme.colorScheme.secondary,
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primaryContainer
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            content()
        }
    }
}

fun Modifier.simpleGradient(
    top: Color,
    mid: Color,
    bottom: Color
): Modifier {
    return this.drawWithCache {
        val gradientBrush = Brush.verticalGradient(listOf(top, mid, bottom))
        onDrawBehind {
            drawRect(gradientBrush, alpha = 1f)
        }
    }
}

@Preview
@Composable
fun SimpleGradientBoxPreview() {
    MedicineAITheme {
        SimpleGradientBackground {

        }
    }
}