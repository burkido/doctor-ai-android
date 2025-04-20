package com.burkido.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginOverGoogleRequest(
    val email: String,
    @SerialName("google_id")
    val googleId: String,
    @SerialName("full_name")
    val username: String
)