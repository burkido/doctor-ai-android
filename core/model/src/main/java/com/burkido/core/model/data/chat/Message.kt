package com.burkido.core.model.data.chat

data class Message(
    val content: String,
    val timestamp: Long,
    val isSentByUser: Boolean,
)