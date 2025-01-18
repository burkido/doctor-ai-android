package com.burkido.core.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class InboxWithMessages(
    @Embedded val inbox: InboxEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "inboxId"
    )
    val messages: List<MessageEntity>
)