package com.burkido.home.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InviteFriendRequest(
    @SerialName("inviter_id")
    val inviterId: String,
    @SerialName("email_to")
    val emailTo: String
)
