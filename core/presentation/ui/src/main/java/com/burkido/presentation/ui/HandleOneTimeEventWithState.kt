package com.burkido.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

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
fun <T> HandleOneTimeEventWithComposable(
    state: T,
    shouldRender: (T) -> Boolean,
    content: @Composable () -> Unit,
) {
    if (shouldRender(state)) {
        content()
    }
}
