package com.burkido.core.database.model

import androidx.room.Embedded
import androidx.room.Relation
import com.burkido.core.database.entity.InboxEntity
import com.burkido.core.database.entity.MessageEntity

//data class ChatResource(
//    @Embedded val inboxEntity: InboxEntity,
//    @Relation(
//        parentColumn = "id",
//        entityColumn = "inboxId"
//    )
//    val messages: List<MessageEntity>
//)

data class ChatResource(
    val chatTitle: String,
    val topicTitle: String,
    val icon: Int,
    val id: Long,
)