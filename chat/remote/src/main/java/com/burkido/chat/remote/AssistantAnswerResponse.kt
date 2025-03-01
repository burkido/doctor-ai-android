package com.burkido.chat.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AssistantAnswerResponse(
    val content: String,
    val title: String?,
    val sources: List<Source> = emptyList()
)

@Serializable
data class Source(
    val authors: String,
    @SerialName("book_title")
    val bookTitle: String,
    val source: String
)