package com.burkido.chat.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.chat.domain.Message
import com.burkido.chat.domain.Source
import com.burkido.chat.presentation.type.MessageType
import com.burkido.chat.presentation.type.TopBarState
import com.burkido.presentation.ui.UiText
import com.burkido.presentation.ui.toIconUi

/**
 * Data class representing the state of the chat UI.
 *
 * @property isLoading Indicates if the chat is currently loading.
 * @property isCreditSufficient Indicates if the user's credit is over.
 * @property isPremium Indicates if the user has a premium account.
 * @property messageState The state of the message input field.
 * @property updatableChatTitleState The state of the chat title input field.
 * @property chatTitle The title of the chat topic.
 * @property messages The list of messages in the chat.
 * @property selectedMessageIds The set of selected message IDs.
 * @property userMessage The message from the user.
 * @property navigateToBack Indicates if the navigation should go back.
 * @property isSearching Indicates if a search is currently active.
 * @property searchResults The list of messages matching the search query.
 * @property currentSearchResultIndex The index of the current search result.
 */
data class ChatState(
    val isLoading: Boolean = false,
    val isCreditSufficient: Boolean = true,
    val isPremium: Boolean = false,
    val messageState: TextFieldState = TextFieldState(),
    val updatableChatTitleState: TextFieldState = TextFieldState(),
    val chatTitle: String = "",
    val messages: List<MessageUi> = emptyList(),
    val selectedMessageIds: Set<Long> = emptySet(),
    val searchMessageState: TextFieldState = TextFieldState(),
    val topBarState: TopBarState = TopBarState.DEFAULT,
    val showMedicalWarning: Boolean = false,
    val userMessage: UiText = UiText.Empty,
    val navigateToBack: Boolean = false,
    val isSearching: Boolean = false,
    val searchResults: List<MessageUi> = emptyList(),
    val currentSearchResultIndex: Int = -1
)

sealed interface MessageUi {
    val id: Long
    val content: String
    val date: String
    val role: MessageType
    val failed: Boolean
    val read: Boolean
    val icon: Int
}

data class UserMessageUi(
    override val id: Long = 0L,
    override val content: String,
    override val date: String,
    override val role: MessageType = MessageType.USER,
    override val failed: Boolean = false,
    override val read: Boolean = false,
    @DrawableRes override val icon: Int
) : MessageUi

data class AssistantMessageUi(
    override val id: Long = 0L,
    override val content: String,
    override val date: String,
    override val role: MessageType = MessageType.ASSISTANT,
    override val failed: Boolean = false,
    override val read: Boolean = false,
    @DrawableRes override val icon: Int,
    val sources: List<SourceUi> = emptyList()
) : MessageUi

data class SystemMessageUi(
    override val id: Long = 0L,
    override val content: String,
    override val date: String,
    override val role: MessageType = MessageType.SYSTEM,
    override val failed: Boolean = false,
    override val read: Boolean = false,
    @DrawableRes override val icon: Int
) : MessageUi

data class SourceUi(
    val authors: String,
    val bookTitle: String,
    val source: String,
    val score: Double,
    val similarityPercentage: Double
)

fun Message.toUi(): MessageUi {
    return when (val messageType = MessageType.from(role)) {
        MessageType.USER -> UserMessageUi(
            id = id,
            content = content,
            date = timestamp.toString(),
            role = messageType,
            icon = icon.toIconUi(),
            failed = failed,
            read = isRead
        )

        MessageType.ASSISTANT -> AssistantMessageUi(
            id = id,
            content = content,
            date = timestamp.toString(),
            role = messageType,
            icon = icon.toIconUi(),
            failed = failed,
            read = isRead,
            sources = sources.map { it.toUi() }
        )
        else -> SystemMessageUi(
            id = id,
            content = content,
            date = timestamp.toString(),
            role = messageType,
            icon = icon.toIconUi(),
            failed = failed,
            read = isRead
        )
    }
}

fun MessageUi.toDomain(): Message {
    return when (this) {
        is UserMessageUi -> Message(
            id = id,
            content = content,
            timestamp = date.toLong(),
            role = role.name.lowercase(),
            icon = 0,
            failed = failed,
            isRead = read,
            sources = emptyList()
        )

        is AssistantMessageUi -> Message(
            id = id,
            content = content,
            timestamp = date.toLong(),
            role = role.name.lowercase(),
            icon = 0,
            failed = failed,
            isRead = read,
            sources = sources.map { it.toDomain() }
        )

        is SystemMessageUi -> Message(
            id = id,
            content = content,
            timestamp = date.toLong(),
            role = role.name.lowercase(),
            icon = 0,
            failed = failed,
            isRead = read,
            sources = emptyList()
        )
    }
}


fun Source.toUi(): SourceUi = SourceUi(
    authors = authors,
    bookTitle = bookTitle,
    source = source,
    score = score,
    similarityPercentage = similarityPercentage
)

fun SourceUi.toDomain(): Source = Source(
    authors = authors,
    bookTitle = bookTitle,
    source = source,
    score = score,
    similarityPercentage = similarityPercentage
)

