package com.burkido.chat.local

import com.burkido.chat.domain.Inbox
import com.burkido.chat.domain.Message
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity

// I added Entity mappers here, but this file could be located in the data module. These functions will still be
// called from the data module anyway. The reason is that I do not want to add a core:database relation to
// chat:data directly. Because chat:local already has a core:database relation. However, I still need
// to add a relation to chat:domain to reach the domain models. I prefer this approach instead of adding
// core:database to chat:data. Maybe we could add the local data source to the core:database module.

fun MessageEntity.toDomain(): Message {
    return Message(
        content = content,
        timestamp = timestamp,
        role = role,
        failed = failed,
        isRead = isRead
    )
}

fun Message.toEntity(inboxId: Long): MessageEntity {
    return MessageEntity(
        inboxId = inboxId,
        content = content,
        timestamp = timestamp,
        role = role,
        failed = failed,
        isRead = isRead
    )
}

fun Inbox.toEntity(): InboxEntity {
    return InboxEntity(
        chatTitle = chatTitle,
        topicTitle = topicTitle,
        namespace = namespace,
        icon = icon,
        timestamp = timestamp,
        isFavorite = isFavorite,
        lastMessage = lastMessage
    )
}

fun InboxEntity.toDomain(): Inbox {
    return Inbox(
        chatTitle = chatTitle,
        topicTitle = topicTitle,
        namespace = namespace,
        icon = icon,
        timestamp = timestamp,
        isFavorite = isFavorite,
        lastMessage = lastMessage
    )
}