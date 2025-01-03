package com.burkido.chat.presentation

import androidx.compose.foundation.text.input.TextFieldState

data class ChatState(
    val messageState: TextFieldState = TextFieldState(),
    val topicTitle: String = "",
    val messages: List<String> = emptyList(), // todo update after message model is added
    // Events
    val navigateToBack: Boolean = false,
    val navigateToInboxScreen: Boolean = false, // Will be true after clearing the chat
)