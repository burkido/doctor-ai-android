package com.burkido.auth.data

import kotlinx.serialization.SerialName

data class ResetPasswordRequest(
    val token: String,
    @SerialName("new_password")
    val newPassword: String
)
