package com.burkido.chat.remote

import kotlinx.serialization.Serializable

@Serializable
data class AddCreditResponse(
    val credit: Short
)
