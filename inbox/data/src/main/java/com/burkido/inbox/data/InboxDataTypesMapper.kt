package com.burkido.inbox.data

import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.model.InboxResource
import com.burkido.inbox.domain.Inbox

fun Inbox.toEntity(userId: String): InboxEntity {
    return InboxEntity(
        userId = userId,
        topicTitle = topicTitle,
        chatTitle = chatTitle,
        icon = icon,
    )
}

fun InboxResource.toInbox(): Inbox {
    return Inbox(
        id = id,
        topicTitle = topicTitle,
        chatTitle = chatTitle,
        lastMessage = lastMessage,
        timestamp = timestamp,
        isFavorite = isFavorite,
        icon = icon,
    )
}