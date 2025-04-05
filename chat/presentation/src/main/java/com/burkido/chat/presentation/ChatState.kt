package com.burkido.chat.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.chat.domain.Chat
import com.burkido.chat.domain.Message
import com.burkido.presentation.ui.UiText
import com.burkido.presentation.ui.toIconUi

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
    val messages: List<MessageUi> = emptyList(),
    val selectedMessageIds: Set<Long> = emptySet(),
    val userMessage: UiText = UiText.Empty,
    val navigateToBack: Boolean = false
)

data class ChatUi(
    val title: String = "",
    val topic: String = "",
    @DrawableRes val icon: Int = 0,
    val messages: List<MessageUi> = emptyList()
)

data class MessageUi(
    val id: Long = 0L,
    val content: String,
    val date: String,
    val role: MessageType,
    @DrawableRes val icon: Int,
    val failed: Boolean = false,
    val read: Boolean = false,
)

fun Chat.toUi() = ChatUi(
    title = chatTitle,
    topic = topicTitle,
    icon = icon.toIconUi(),
    messages = messages.map { it.toUi() }
)

fun Message.toUi() = MessageUi(
    id = id,
    content = content,
    date = timestamp.toString(),
    role = MessageType.from(role),
    icon = icon.toIconUi(),
    failed = failed,
    read = isRead
)

fun MessageUi.toDomain() = Message(
    id = id,
    content = content,
    timestamp = date.toLong(),
    role = role.name.lowercase(),
    icon = 0,
    failed = failed,
    isRead = read
)