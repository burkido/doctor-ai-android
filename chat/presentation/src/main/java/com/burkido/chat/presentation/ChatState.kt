package com.burkido.chat.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.chat.domain.Message
import com.burkido.presentation.ui.UiText

/**
 * Data class representing the state of the chat UI.
 *
 * @property isLoading Indicates if the chat is currently loading.
 * @property isCreditOver Indicates if the user's credit is over.
 * @property isPremium Indicates if the user has a premium account.
 * @property messageState The state of the message input field.
 * @property updatableChatTitleState The state of the chat title input field.
 * @property chatTitle The title of the chat topic.
 * @property messages The list of messages in the chat.
 * @property selectedMessageIds The set of selected message IDs.
 * @property listFirstVisibleItem The index of the first visible item in the message list.
 * @property userMessage The message from the user.
 * @property navigateToBack Indicates if the navigation should go back.
 */
data class ChatState(
    val isLoading: Boolean = false,
    val isCreditOver: Boolean = false,
    val isPremium: Boolean = false,
    val messageState: TextFieldState = TextFieldState(),
    val updatableChatTitleState: TextFieldState = TextFieldState(),
    val chatTitle: String = "",
    val messages: List<Message> = emptyList(),
    val selectedMessageIds: Set<Long> = emptySet(),
    val listFirstVisibleItem: Int = messages.size - 1,
    val userMessage: UiText = UiText.Empty,
    val navigateToBack: Boolean = false
)

data class MessageUi(
    val id: Long = 0L,
    val content: String,
    val timestamp: Long,
    @DrawableRes val icon: Int,
    val role: String,
    val failed: Boolean = false,
    val isRead: Boolean = false
)