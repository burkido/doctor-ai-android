package com.burkido.inbox.domain

data class Inbox(
    val id: Long,
    val topicTitle: String,
    val chatTitle: String,
    val lastMessage: String,
    val timestamp: Long,
    val isFavorite: Boolean,
    val icon: Int
)
