package com.burkido.core.database.model

data class InboxResource(
    val id: Long,
    val topicTitle: String,
    val chatTitle: String,
    val namespace: String,
    val lastMessage: String,
    val timestamp: Long,
    val isFavorite: Boolean,
    val icon: Int
)
