package com.burkido.chat.domain

data class AssistantAnswer(
    val content: String,
    val title: String?,
    val sources: List<Source>?,
    val remainingCredit: Short,
    val isCreditSufficient: Boolean
)

data class Source(
    val authors: String,
    val bookTitle: String,
    val source: String,
    val score: Double,
    val similarityPercentage: Double
)

data class HistoryItem(
    val role: String,
    val content: String
)