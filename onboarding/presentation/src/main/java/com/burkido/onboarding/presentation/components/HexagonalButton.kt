package com.burkido.onboarding.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HexagonalButton(
    modifier: Modifier = Modifier,
    iconSize: Dp = 80.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier.shadow(32.dp, shape = PolygonShape(sides = 6))
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(iconSize)
                .clip(PolygonShape(sides = 6))
                .background(Color(0xFF054140))
        ) {
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Next",
                tint = Color.White
            )
        }
    }
}


// Custom shape for a hexagonal button
class PolygonShape(private val sides: Int) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path().apply {
            val angle = 2.0 * Math.PI / sides
            val radius = minOf(size.width, size.height) / 2
            for (i in 0 until sides) {
                val x = (radius * cos(angle * i)).toFloat() + size.width / 2
                val y = (radius * sin(angle * i)).toFloat() + size.height / 2
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        return Outline.Generic(path)
    }
}


@Preview(showBackground = true)
@Composable
private fun HexagonalButtonPreview() {
    MedicineAITheme {
        HexagonalButton(
            onClick = {}
        )
    }
}
