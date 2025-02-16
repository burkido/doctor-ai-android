package com.burkido.core.model.data.inbox

data class Inbox(
    val topicTitle: String,
    val chatTitle: String,
    val namespace: String,
    val lastMessage: String,
    val timestamp: Long
)