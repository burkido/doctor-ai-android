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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.halilibo.richtext.commonmark.CommonmarkAstNodeParser
import com.halilibo.richtext.markdown.BasicMarkdown
import com.halilibo.richtext.ui.material3.RichText
import kotlinx.coroutines.delay
import java.text.BreakIterator
import java.text.StringCharacterIterator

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

@Composable
fun TypewriterMarkdownEffect(
    text: String,
    modifier: Modifier = Modifier,
    characterDelay: Long = 50L,
    onAnimationFinished: () -> Unit
) {
    val pinnableContainer = LocalPinnableContainer.current
    
    // Use BreakIterator as recommended by Android documentation
    val breakIterator = remember(text) { BreakIterator.getCharacterInstance() }
    val parser = remember { CommonmarkAstNodeParser() }
    
    var substringText by remember(text) { mutableStateOf("") }
    
    DisposableEffect(LocalPinnableContainer.current) {
        val pinnedHandle = pinnableContainer?.pin()
        onDispose { pinnedHandle?.release() }
    }

    // Only parse and render if there's text to display
    if (substringText.isNotEmpty()) {
        val astNode = remember(substringText) {
            parser.parse(substringText)
        }
        
        RichText(modifier = modifier.fillMaxWidth()) {
            BasicMarkdown(astNode)
        }
    }

    LaunchedEffect(text) {
        substringText = ""
        if (text.isNotEmpty()) {
            breakIterator.text = StringCharacterIterator(text)
            
            var nextIndex = breakIterator.next()
            // Iterate over the string by character boundary
            while (nextIndex != BreakIterator.DONE) {
                substringText = text.subSequence(0, nextIndex).toString()
                nextIndex = breakIterator.next()
                delay(characterDelay)
            }
        }
        onAnimationFinished()
    }
}

/**
 * Alternative implementation that follows exactly the Android documentation pattern.
 * This version is more performant for very long texts but doesn't handle markdown during animation.
 * After animation completes, it switches to full markdown rendering.
 */
@Composable
fun TypewriterMarkdownEffectOptimized(
    text: String,
    modifier: Modifier = Modifier,
    characterDelay: Long = 50L,
    onAnimationFinished: () -> Unit
) {
    val pinnableContainer = LocalPinnableContainer.current
    
    // Use BreakIterator as recommended by Android documentation
    val breakIterator = remember(text) { BreakIterator.getCharacterInstance() }
    val parser = remember { CommonmarkAstNodeParser() }
    
    var substringText by remember(text) { mutableStateOf("") }
    var animationComplete by remember(text) { mutableStateOf(false) }
    
    DisposableEffect(LocalPinnableContainer.current) {
        val pinnedHandle = pinnableContainer?.pin()
        onDispose { pinnedHandle?.release() }
    }

    if (animationComplete) {
        // Show full markdown after animation is complete
        val astNode = remember(text) { parser.parse(text) }
        RichText(modifier = modifier.fillMaxWidth()) {
            BasicMarkdown(astNode)
        }
    } else {
        // Show plain text during animation for better performance
        Text(
            text = substringText,
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }

    LaunchedEffect(text) {
        substringText = ""
        animationComplete = false
        
        if (text.isNotEmpty()) {
            breakIterator.text = StringCharacterIterator(text)
            
            var nextIndex = breakIterator.next()
            // Iterate over the string by character boundary
            while (nextIndex != BreakIterator.DONE) {
                substringText = text.subSequence(0, nextIndex).toString()
                nextIndex = breakIterator.next()
                delay(characterDelay)
            }
        }
        
        animationComplete = true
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

@Preview
@Composable
private fun TypewriterMarkdownPreview() {
    MedicineAITheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(MaterialTheme.spacing.medium),
        ) {
            TypewriterMarkdownEffect(
                text = """
                # Medical AI Assistant 🩺
                
                This is a **typewriter effect** with *markdown support*! It now handles:
                
                - Emojis correctly 😊 👨‍⚕️ 🧬
                - Code blocks: `diagnosis()`  
                - **Bold** and *italic* text
                - [Links](https://example.com) 
                
                Character-by-character animation using BreakIterator! 🎯
                """.trimIndent(),
                modifier = Modifier,
                characterDelay = 75L,
                onAnimationFinished = { }
            )
        }
    }
}

@Preview
@Composable
private fun TypewriterMarkdownOptimizedPreview() {
    MedicineAITheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(MaterialTheme.spacing.medium),
        ) {
            TypewriterMarkdownEffectOptimized(
                text = """
                # Optimized Version 🚀
                
                This shows **plain text** during animation, then switches to full **markdown rendering** at the end.
                
                Better for performance with very long medical responses! 💊
                """.trimIndent(),
                modifier = Modifier,
                characterDelay = 50L,
                onAnimationFinished = { }
            )
        }
    }
}