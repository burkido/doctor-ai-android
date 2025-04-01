package com.burkido.inbox.data

import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.model.InboxResource
import com.burkido.inbox.domain.Inbox

fun Inbox.toEntity(): InboxEntity {
    return InboxEntity(
        topicTitle = topicTitle,
        chatTitle = chatTitle,
        icon = 0, // Assuming a default icon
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