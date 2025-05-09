package com.burkido.chat.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AssistantAnswerResponse(
    val content: String,
    val title: String?,
    val sources: List<Source> = emptyList(),
    @SerialName("remaining_credit")
    val remainingCredit: Short,
    @SerialName("is_credit_sufficient")
    val isCreditSufficient: Boolean
)

@Serializable
data class Source(
    val authors: String,
    @SerialName("book_title")
    val bookTitle: String,
    val source: String,
    val score: Double,
    @SerialName("similarity_percentage")
    val similarityPercentage: Double
)