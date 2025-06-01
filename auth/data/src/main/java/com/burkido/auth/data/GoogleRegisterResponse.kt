package com.burkido.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GoogleRegisterResponse(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("refresh_token")
    val refreshToken: String,
    @SerialName("token_type")
    val tokenType: String,
    @SerialName("user_id")
    val userId: String,
    @SerialName("is_premium")
    val isPremium: Boolean,
    @SerialName("is_anonymous")
    val isAnonymous: Boolean = false,
    @SerialName("remaining_credits")
    val remainingCredits: Short = 10
)
