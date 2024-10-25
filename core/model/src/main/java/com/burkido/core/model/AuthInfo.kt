package com.burkido.core.model

data class AuthInfo(
    val accessToken: String,
    val refreshToken: String,
    val userId: String
)
