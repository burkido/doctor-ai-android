package com.burkido.core.model.data.chat

import kotlinx.serialization.Serializable

@Serializable
data class ChatResponse(
    val content: String,
    val title: String?
)
