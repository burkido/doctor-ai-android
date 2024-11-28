package com.burkido.home.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.burkido.presentation.designsystem.theme.BoltIcon

@Preview
@Composable
fun CircleWithDynamicBorderAndContent() {
    Box(
        modifier = Modifier,
        contentAlignment = Alignment.Center
    ) {
        // Main Circle with dynamic border
        Box(
            modifier = Modifier
                .size(300.dp)
                .background(
                    brush = radialGradientBorder(Color(0xFF226A4C)),
                    shape = CircleShape
                )
                .padding(8.dp) // Padding to create a border effect
                .background(MaterialTheme.colorScheme.surface, shape = CircleShape) // Inner circle color
        ) {
            // Content inside the circle
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = BoltIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface, // Icon color
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Hi, Todd 👋",
                    color = MaterialTheme.colorScheme.onSurface, // Text color
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap to chat",
                    color = MaterialTheme.colorScheme.primary, // Highlight color
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Helper function to create a gradient for the border
@Composable
fun radialGradientBorder(primaryColor: Color): Brush {
    return Brush.sweepGradient(
        colors = listOf(
            primaryColor.copy(alpha = 0.8f), // Thickest section (bottom-right)
            primaryColor.copy(alpha = 0.4f), // Medium section
            primaryColor.copy(alpha = 0.2f), // Thinnest section (top-left)
            primaryColor.copy(alpha = 0.4f), // Medium section
            primaryColor.copy(alpha = 0.8f) // Loop back to thickest
        )
    )
}


