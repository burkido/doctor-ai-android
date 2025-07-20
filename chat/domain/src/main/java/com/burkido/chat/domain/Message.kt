package com.burkido.chat.domain

data class Message(
    val id: Long = 0L,
    val content: String,
    val timestamp: Long,
    val role: String,
    val icon: Int,
    val failed: Boolean = false,
    val isRead: Boolean = false,
    val hasSufficientCredit: Boolean = true,
    val sources: List<Source> = emptyList()
)

fun Message.toHistoryItem() = HistoryItem(
    role = role,
    content = content
)