package com.burkido.presentation.designsystem.components.background

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun CloudMistBackground(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.roundToPx() }
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.roundToPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Base gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFB3E5FC), Color(0xFFE1F5FE), Color.White),
                        startY = screenHeightPx / 2f
                    )
                )
        )

        // Cloud-like shapes
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.5f),
                radius = size.minDimension / 6,
                center = Offset(x = size.width / 3, y = size.height / 4)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.3f),
                radius = size.minDimension / 5,
                center = Offset(x = size.width / 1.5f, y = size.height / 3)
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

@PreviewLightDark
@Composable
fun CloudMistBackgroundPreview() {
    MedicineAITheme {
        CloudMistBackground {
        }
    }
}
