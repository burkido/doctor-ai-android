package com.burkido.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    @SerialName("invite_code") val inviteCode: String?,
    @SerialName("inviter_id") val inviterId: String?
)
