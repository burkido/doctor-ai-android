package com.burkido.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.burkido.core.model.data.inbox.Inbox

@Entity(tableName = "inbox")
data class InboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatTitle: String,
    val topicTitle: String,
    val icon: Int, // Store the resource name or URL if needed
    val timestamp: Long, // Use epoch time for easier sorting
    val isFavorite: Boolean = false,
    val lastMessage: String
)

fun InboxEntity.toExternalModel() = Inbox(
    topicTitle = topicTitle,
    chatTitle = chatTitle,
    description = lastMessage,
    timestamp = timestamp
)