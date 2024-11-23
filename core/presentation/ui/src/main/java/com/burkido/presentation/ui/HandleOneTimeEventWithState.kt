package com.burkido.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

@Composable
fun <T> ObserveStateChange(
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
fun <T> RenderStateChange(
    state: T,
    shouldRender: (T) -> Boolean,
    content: @Composable () -> Unit,
    onClear: () -> Unit
) {
    val currentOnClear by rememberUpdatedState(onClear)

    if (shouldRender(state)) {
        content() // Render the composable
        SideEffect {
            currentOnClear()
        }
    }
}
