package com.burkido.auth.data

data class VerifyAccountRequest(
    val userId: String,
    val code: String
)