package com.burkido.chat.data

import com.burkido.chat.domain.AssistantAnswer
import com.burkido.chat.domain.Chat
import com.burkido.chat.domain.HistoryItem
import com.burkido.chat.domain.Inbox
import com.burkido.chat.domain.Message
import com.burkido.chat.domain.Source
import com.burkido.chat.remote.AssistantAnswerResponse
import com.burkido.chat.remote.HistoryItemRequest
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity
import com.burkido.core.database.model.ChatResource

fun ChatResource.toDomain() = Chat(
    chatTitle = inboxEntity.chatTitle,
    topicTitle = inboxEntity.topicTitle,
    icon = inboxEntity.icon,
    messages = messages.asReversed().map { it.toDomain() }
)

fun MessageEntity.toDomain() = Message(
    id = id,
    content = content,
    timestamp = timestamp,
    role = role,
    failed = failed,
    isRead = isRead
)

fun Message.toEntity(inboxId: Long) = MessageEntity(
    inboxId = inboxId,
    content = content,
    timestamp = timestamp,
    role = role,
    failed = failed,
    isRead = isRead
)

fun InboxEntity.toDomain() = Inbox(
    topicTitle = topicTitle,
    chatTitle = chatTitle,
    isFavorite = isFavorite,
    icon = icon
)

fun Inbox.toEntity() = InboxEntity(
    topicTitle = topicTitle,
    chatTitle = chatTitle,
    isFavorite = isFavorite,
    icon = icon
)

fun AssistantAnswerResponse.toDomain() = AssistantAnswer(
    content = content,
    title = title,
    sources = sources.distinctBy {
        "${it.authors}_${it.source}_${it.bookTitle}"    // unique identifier for each source
    }.map { remoteSource ->
        Source(
            authors = remoteSource.authors,
            bookTitle = remoteSource.bookTitle,
            source = remoteSource.source,
            score = remoteSource.score,
            similarityPercentage = remoteSource.similarityPercentage
        )
    },
    remainingCredit = remainingCredit,
    isCreditSufficient = isCreditSufficient
)

fun HistoryItem.toRequest() = HistoryItemRequest(
    role = role,
    content = content
)

fun List<HistoryItem>.toRequest() = map { it.toRequest() }