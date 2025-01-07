package com.burkido.core.database.entity

import androidx.room.Embedded
import androidx.room.Relation
import com.burkido.core.model.data.inbox.Inbox

data class InboxWithMessages(
    @Embedded val inbox: InboxEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "inboxId"
    )
    val messages: List<MessageEntity>
)

fun InboxWithMessages.toExternalModel(): Inbox {
    return Inbox(
        topicTitle = inbox.topicTitle,
        chatTitle = inbox.chatTitle,
        namespace = inbox.namespace,
        lastMessage = inbox.lastMessage,
        timestamp = inbox.timestamp
    )
}

fun List<InboxWithMessages>.toExternalModels(): List<Inbox> {
    return this.map { it.toExternalModel() }
}