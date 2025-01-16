package com.burkido.chat.presentation.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * A composable function that displays text with animated letters, combining typewriter and per-letter animations.
 *
 * @param text The input text to be displayed with animations
 * @param minDelayInMillis The minimum delay before revealing each letter
 * @param maxDelayInMillis The maximum delay before revealing each letter
 * @param letterAnimationDuration Duration of each letter's animation in milliseconds
 * @param onEffectCompleted Callback invoked when all animations complete
 */
@Composable
fun AnimatedTypewriterText(
    text: String,
    minDelayInMillis: Long = 10,
    maxDelayInMillis: Long = 50,
    letterAnimationDuration: Int = 500,
    onEffectCompleted: () -> Unit = {}
) {
    // Track which letters should be visible
    var visibleCharacters by remember { mutableStateOf(0) }

    // Launch reveal effect
    LaunchedEffect(text) {
        text.forEachIndexed { index, _ ->
            visibleCharacters = index + 1
            delay(Random.nextLong(minDelayInMillis, maxDelayInMillis))
        }
        onEffectCompleted()
    }

    Row(modifier = Modifier) {
        text.forEachIndexed { index, char ->
            AnimatedLetter(
                letter = char,
                visible = index < visibleCharacters,
                animationDuration = letterAnimationDuration
            )
        }
    }
}

@Composable
private fun AnimatedLetter(
    letter: Char,
    visible: Boolean,
    animationDuration: Int
) {
    val transition = updateTransition(
        targetState = visible,
        label = "LetterAnimation"
    )

    // Scale animation
    val scale by transition.animateFloat(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        },
        label = "Scale"
    ) { isVisible ->
        if (isVisible) 1f else 0f
    }

    // Alpha animation
    val alpha by transition.animateFloat(
        transitionSpec = {
            tween(durationMillis = animationDuration)
        },
        label = "Alpha"
    ) { isVisible ->
        if (isVisible) 1f else 0f
    }

    // Rotation animation
    val rotation by transition.animateFloat(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        },
        label = "Rotation"
    ) { isVisible ->
        if (isVisible) 0f else -180f
    }

    Box {
        Text(
            text = letter.toString(),
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
                .graphicsLayer(
                    rotationX = rotation,
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                )
        )
    }
}

// Example usage:
@Composable
fun ExampleUsage() {
    AnimatedTypewriterText(
        text = "Hello, World!",
        minDelayInMillis = 50,
        maxDelayInMillis = 150,
        letterAnimationDuration = 500
    )
}