package com.burkido.home.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RedeemCodeRequest(
    @SerialName("user_id")
    val userId: String,
    val code: String
)
