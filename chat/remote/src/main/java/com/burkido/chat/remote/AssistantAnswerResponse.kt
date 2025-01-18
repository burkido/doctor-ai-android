package com.burkido.chat.remote

import kotlinx.serialization.Serializable

@Serializable
data class AssistantAnswerResponse(
    val content: String,
    val title: String?
)