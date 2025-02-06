package com.burkido.chat.presentation

import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.chat.domain.Message
import com.burkido.presentation.ui.UiText

data class ChatState(
    val isLoading : Boolean = false,
    val messageState: TextFieldState = TextFieldState(),
    val updatableChatTitleState: TextFieldState = TextFieldState(),
    val topicTitle: String = "",
    val isCreditOver: Boolean = false,
    val messages: List<Message> = emptyList(),
    val listFirstVisibleItem: Int = messages.size - 1,
    val isPremium: Boolean = false,
    // Events
    val userMessage: UiText = UiText.Empty,
    val navigateToBack: Boolean = false,
    val navigateToInboxScreen: Boolean = false,
    val navigateToNewChatScreen: Boolean = false,
)