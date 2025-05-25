package com.burkido.chat.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(
    val history: List<HistoryItemRequest>,
    val message: String,
    val topic: String,
    val namespace: String,
    @SerialName("assistant_type")
    val assistantType: String = "doctor",
    val language: String
)