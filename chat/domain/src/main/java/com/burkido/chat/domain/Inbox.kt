package com.burkido.chat.domain

data class Inbox(
    val topicTitle: String,
    val chatTitle: String,
    val namespace: String,
    val lastMessage: String,
    val timestamp: Long,
    val isFavorite: Boolean,
    val icon: Int
)