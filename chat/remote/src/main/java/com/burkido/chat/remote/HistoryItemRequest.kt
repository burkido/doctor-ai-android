package com.burkido.chat.remote

import kotlinx.serialization.Serializable

@Serializable
data class HistoryItemRequest(
    val role: String,
    val content: String
)