package com.burkido.chat.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypewriterEffect(
    text: String,
    modifier: Modifier = Modifier,
    wordDelay: Long = 100L,
    onAnimationFinished: () -> Unit
) {
    val pinnableContainer = LocalPinnableContainer.current

    val words = text.split(" ")
    val visibleWordCount = remember { mutableIntStateOf(0) }

    DisposableEffect(LocalPinnableContainer.current) {
        val pinnedHandle = pinnableContainer?.pin()
        onDispose { pinnedHandle?.release() }
    }

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalArrangement = Arrangement.Center
    ) {
        words.forEachIndexed { index, word ->
            AnimatedVisibility(
                visible = index < visibleWordCount.intValue,
                enter = fadeIn(
                    animationSpec = tween(
                        durationMillis = 500,
                        easing = FastOutLinearInEasing
                    )
                )
            ) {
                Text(
                    text = "$word ",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    LaunchedEffect(text) {
        visibleWordCount.intValue = 0
        words.forEachIndexed { index, _ ->
            delay(wordDelay)
            visibleWordCount.intValue = index + 1
        }
        onAnimationFinished()
    }
}

@Preview
@Composable
private fun AnimationTypewriterPreview() {
    MedicineAITheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(MaterialTheme.spacing.medium),
        ) {
            TypewriterEffect(
                text = "Hello, this is a typewriter animation! I hope you like it. And I hope you are having a great day. Goodbye!",
                modifier = Modifier,
                wordDelay = 100L,
                onAnimationFinished = { }
            )
        }
    }
}