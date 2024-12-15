package com.burkido.chat.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier, // Added Modifier parameter
    delayTimeInMillis: Long = 30,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    onFinished: () -> Unit
) {
    var visibleLetters by remember { mutableIntStateOf(0) }

    LaunchedEffect(text) {
        text.forEachIndexed { index, _ ->
            delay(delayTimeInMillis)
            visibleLetters = index + 1
        }
        onFinished()
    }

    FlowRow(
        modifier = modifier
    ) {
        text.forEachIndexed { index, char ->
            AnimatedLetter(
                char = char,
                isVisible = index < visibleLetters,
                style = style,
                color = color,
            )
        }
    }
}


@Composable
private fun AnimatedLetter(
    char: Char,
    isVisible: Boolean,
    style: TextStyle,
    color: Color,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn(),
    ) {
        Text(
            text = char.toString(),
            style = style,
            color = color,
        )
    }
}

@PreviewLightDark
@Composable
fun TypewriterTextPreview() {
    TypewriterText(
        text = "Hello, World!",
        onFinished = {}
    )
}