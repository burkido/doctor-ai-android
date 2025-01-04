package com.burkido.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.burkido.core.model.data.chat.Message

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = InboxEntity::class,
            parentColumns = ["id"],
            childColumns = ["inboxItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["inboxItemId"])]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inboxItemId: Long, // Foreign key linking to ChatItem
    val content: String,
    val timestamp: Long,
    val isSentByUser: Boolean
)

fun MessageEntity.toExternalModel() = Message(
    content = content,
    timestamp = timestamp,
    isSentByUser = isSentByUser
)

