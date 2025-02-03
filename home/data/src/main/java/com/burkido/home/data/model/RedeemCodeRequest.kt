package com.burkido.home.data.model

import kotlinx.serialization.SerialName

data class RedeemCodeRequest(
    @SerialName("user_id")
    val userId: String,
    val code: String
)
