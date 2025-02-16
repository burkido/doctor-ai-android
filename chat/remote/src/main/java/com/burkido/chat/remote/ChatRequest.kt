package com.burkido.chat.remote

import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(
    val history: List<HistoryItemRequest>,
    val message: String,
    val namespace: String
)