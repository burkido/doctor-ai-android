package com.burkido.chat.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimationTypewriter(
    text: String,
    animationType: @Composable (Boolean, @Composable () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    wordDelay: Long = 100L,
    onAnimationFinished: () -> Unit
) {
    val words = text.split(" ")
    val visibleWordCount = remember { mutableIntStateOf(0) }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.Start,
        verticalArrangement = Arrangement.Center
    ) {
        words.forEachIndexed { index, word ->
            animationType(index < visibleWordCount.intValue) {
                Text(
                    text = "$word ",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    LaunchedEffect(text) {
        visibleWordCount.intValue = 0
        words.indices.forEach { index ->
            delay(wordDelay)
            visibleWordCount.intValue = index + 1
        }
        onAnimationFinished()
    }
}

//class TypewriterAnimator(
//    private val coroutineScope: CoroutineScope,
//    private val wordDelay: Long = 300L,
//    private val onAnimationStarted: () -> Unit = {},
//    private val onAnimationFinished: () -> Unit = {}
//) {
//    private var animationJob: Job? = null
//    private val visibleWordCount = mutableIntStateOf(0)
//    private var words: List<String> = emptyList()
//
//    fun isWordVisible(index: Int): Boolean = index < visibleWordCount.intValue
//
//    fun startAnimation(text: String) {
//        // Cancel existing animation if running
//        animationJob?.cancel()
//
//        words = text.split(" ")
//        visibleWordCount.intValue = 0
//
//        animationJob = coroutineScope.launch {
//            onAnimationStarted()
//            words.indices.forEach { index ->
//                delay(wordDelay)
//                visibleWordCount.intValue = index + 1
//            }
//            onAnimationFinished()
//        }
//    }
//
//    fun reset() {
//        animationJob?.cancel()
//        visibleWordCount.intValue = 0
//    }
//
//    fun release() {
//        animationJob?.cancel()
//        animationJob = null
//    }
//}
//
//@Composable
//fun rememberTypewriterAnimator(
//    wordDelay: Long = 300L,
//    onAnimationStarted: () -> Unit = {},
//    onAnimationFinished: () -> Unit = {}
//): TypewriterAnimator {
//    val coroutineScope = rememberCoroutineScope()
//    val animator = remember {
//        TypewriterAnimator(
//            coroutineScope = coroutineScope,
//            wordDelay = wordDelay,
//            onAnimationStarted = onAnimationStarted,
//            onAnimationFinished = onAnimationFinished
//        )
//    }
//
//    DisposableEffect(Unit) {
//        onDispose {
//            animator.release()
//        }
//    }
//
//    return animator
//}
//
//@OptIn(ExperimentalLayoutApi::class)
//@Composable
//fun AnimationTypewriter(
//    text: String,
//    animationType: @Composable (Boolean, @Composable () -> Unit) -> Unit,
//    modifier: Modifier = Modifier,
//    wordDelay: Long = 300L,
//    onAnimationStarted: () -> Unit = {},
//    onAnimationFinished: () -> Unit = {}
//) {
//    val animator = rememberTypewriterAnimator(
//        wordDelay = wordDelay,
//        onAnimationStarted = onAnimationStarted,
//        onAnimationFinished = onAnimationFinished
//    )
//    val words = text.split(" ")
//
//    FlowRow(
//        modifier = modifier,
//        horizontalArrangement = Arrangement.Start,
//        verticalArrangement = Arrangement.Center
//    ) {
//        words.forEachIndexed { index, word ->
//            animationType(animator.isWordVisible(index)) {
//                Text(
//                    text = "$word ",
//                    style = MaterialTheme.typography.bodyMedium
//                )
//            }
//        }
//    }
//
//    LaunchedEffect(text) {
//        animator.startAnimation(text)
//    }
//}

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
            AnimationTypewriter(
                text = "Hello, this is a typewriter animation! I hope you like it. And I hope you are having a great day. Goodbye!",
                animationType = { visible, content ->
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioHighBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        )
                    ) { content() }
                },
                modifier = Modifier,
                wordDelay = 100L,
                onAnimationFinished = { }
            )
        }
    }
}