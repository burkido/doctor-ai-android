package com.burkido.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AccessTokenRequest(
    @SerialName("refresh_token")
    val refreshToken: String,
)
