package com.burkido.chat.remote

import kotlinx.serialization.Serializable

@Serializable
data class AddCreditRequest(val amount: Int)
