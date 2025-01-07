package com.burkido.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.burkido.core.model.data.chat.Message

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inboxId: Long,
    val content: String,
    val timestamp: Long,
    val role: String,
    val failed: Boolean = false
)

fun MessageEntity.toExternalModel() = Message(
    content = content,
    timestamp = timestamp,
    role = role,
    failed = failed
)