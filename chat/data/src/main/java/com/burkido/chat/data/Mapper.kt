package com.burkido.chat.data

import com.burkido.chat.domain.AssistantAnswer
import com.burkido.chat.domain.HistoryItem
import com.burkido.chat.domain.Inbox
import com.burkido.chat.domain.Message
import com.burkido.chat.domain.Source
import com.burkido.chat.remote.AssistantAnswerResponse
import com.burkido.chat.remote.HistoryItemRequest
import com.burkido.core.database.converter.SourceConverter
import com.burkido.core.database.converter.SourceForTypeConverter
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity

fun MessageEntity.toDomain() = Message(
    id = id,
    content = content,
    timestamp = timestamp,
    role = role,
    icon = icon,
    failed = failed,
    isRead = isRead,
    hasSufficientCredit = hasSufficientCredit,
    sources = SourceConverter().toSourceList(sourcesJson).toDomain()
)

fun Message.toEntity(inboxId: Long) = MessageEntity(
    inboxId = inboxId,
    content = content,
    timestamp = timestamp,
    role = role,
    icon = icon,
    failed = failed,
    isRead = isRead,
    hasSufficientCredit = hasSufficientCredit,
    sourcesJson = SourceConverter().fromSourceList(sources.toTypeConverterModel())
)

fun InboxEntity.toDomain() = Inbox(
    topicTitle = topicTitle,
    chatTitle = chatTitle,
    isFavorite = isFavorite,
    icon = icon
)

fun Inbox.toEntity(userId: String) = InboxEntity(
    userId = userId,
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

fun List<Source>.toTypeConverterModel() = map { remoteSource ->
    SourceForTypeConverter(
        authors = remoteSource.authors,
        bookTitle = remoteSource.bookTitle,
        source = remoteSource.source,
        score = remoteSource.score,
        similarityPercentage = remoteSource.similarityPercentage
    )
}

fun List<SourceForTypeConverter>.toDomain(): List<Source> {
    return map { localSource ->
        Source(
            authors = localSource.authors,
            bookTitle = localSource.bookTitle,
            source = localSource.source,
            score = localSource.score,
            similarityPercentage = localSource.similarityPercentage
        )
    }
}