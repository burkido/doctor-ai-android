package com.burkido.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerifyAccountRequest(
    @SerialName("user_id")
    val userId: String,
    val code: String
)