package com.burkido.chat.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay
import org.w3c.dom.Text

@Composable
fun TypewriterText(
    text: String,
    delayTimeInMillis: Long = 50,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit
) {
    var displayText by remember { mutableStateOf("") }

    LaunchedEffect(text) {
        text.forEachIndexed { _, char ->
            delay(delayTimeInMillis)
            displayText += char
        }
        onFinished()
    }
    Text(
        text = displayText,
        modifier = modifier,
        style = style,
        color = color
    )
}