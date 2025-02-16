package com.burkido.core.model.data.chat

import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(
    val history: List<HistoryItem>,
    val message: String,
    val namespace: String
)

@Serializable
data class HistoryItem(
    val role: String,
    val content: String
)