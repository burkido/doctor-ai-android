package com.burkido.core.model.data.chat

data class Message(
    val content: String,
    val timestamp: Long,
    val role: String,
    val failed: Boolean = false,
    val isRead: Boolean = false
)

fun Message.toHistoryItem(): HistoryItem {
    return HistoryItem(role = role, content = content)
}