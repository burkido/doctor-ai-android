package com.burkido.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

@Composable
fun <T> HandleOneTimeEvent(
    state: T,
    condition: (T) -> Boolean,
    onEvent: () -> Unit,
    onClear: () -> Unit
) {
    val currentOnChange by rememberUpdatedState(onEvent)
    val currentClearAction by rememberUpdatedState(onClear)

    LaunchedEffect(state) {
        if (condition(state)) {
            currentOnChange()
            currentClearAction()
        }
    }
}

@Composable
fun <T> HandleOneTimeEventContent(
    state: T,
    condition: (T) -> Boolean,
    content: @Composable () -> Unit,
) {
    if (condition(state)) {
        content()
    }
}

@Composable
fun <T> HandleOneTimeEventContentWithTimedDialog(
    state: T,
    condition: (T) -> Boolean,
    durationMillis: Long = 2000L,
    content: @Composable () -> Unit,
    onTimerComplete: () -> Unit = { },
) {
    var shouldShow by remember { mutableStateOf(false) }

    LaunchedEffect(state) {
        shouldShow = condition(state)
    }

    LaunchedEffect(key1 = state) {
        if (shouldShow) {
            delay(durationMillis)
            shouldShow = false
            onTimerComplete.invoke()
        }
    }

    if (shouldShow) {
        content()
    }
}
