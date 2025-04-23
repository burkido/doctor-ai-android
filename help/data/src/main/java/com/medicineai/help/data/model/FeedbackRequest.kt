package com.medicineai.help.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FeedbackRequest(
    val content: String
)