package com.burkido.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterOverGoogleRequest(
    @SerialName("google_id") val googleId: String,
    val email: String,
    @SerialName("full_name") val fullName: String,
)