package com.burkido.inbox.data

import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.model.InboxResource
import com.burkido.inbox.domain.Inbox

fun InboxEntity.toInbox(): Inbox {
    return Inbox(
        id = id,
        topicTitle = topicTitle,
        chatTitle = chatTitle,
        namespace = namespace,
        lastMessage = lastMessage,
        timestamp = timestamp,
        isFavorite = isFavorite
    )
}

fun Inbox.toEntity(): InboxEntity {
    return InboxEntity(
        topicTitle = topicTitle,
        chatTitle = chatTitle,
        namespace = namespace,
        lastMessage = lastMessage,
        icon = 0, // Assuming a default value for icon
        timestamp = timestamp
    )
}

fun InboxResource.toInbox(): Inbox {
    return Inbox(
        id = id,
        topicTitle = topicTitle,
        chatTitle = chatTitle,
        namespace = namespace,
        lastMessage = lastMessage,
        timestamp = timestamp,
        isFavorite = isFavorite
    )
}