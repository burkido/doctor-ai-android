package com.burkido.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color

/**
 * A composable that handles loading state animations and content visibility automatically.
 * When isLoading is true, it shows a gradient animation and hides content.
 * When isLoading is false, it shows the content with normal background.
 */
@Composable
fun LoadingContainer(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    backgroundModifier: Modifier = Modifier,
    loadingPrimaryColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
    loadingContainerColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .conditional(
                condition = isLoading,
                ifTrue = {
                    animatedGradient(
                        primaryColor = loadingPrimaryColor,
                        containerColor = loadingContainerColor
                    )
                },
                ifFalse = {
                    backgroundModifier
                }
            )
    ) {
        // This box will be invisible when loading but preserves layout space
        Box(
            modifier = Modifier.alpha(if (isLoading) 0f else 1f)
        ) {
            content()
        }
    }
}