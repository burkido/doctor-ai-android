package com.burkido.inbox.domain

data class Inbox(
    val id: Long,
    val topicTitle: String,
    val chatTitle: String,
    val namespace: String,
    val lastMessage: String,
    val timestamp: Long,
    val isFavorite: Boolean,
)
