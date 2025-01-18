package com.burkido.chat.domain

data class AssistantAnswer(
    val content: String,
    val title: String?
)

data class HistoryItem(
    val role: String,
    val content: String
)