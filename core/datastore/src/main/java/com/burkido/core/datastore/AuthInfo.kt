package com.burkido.core.datastore

import kotlinx.serialization.Serializable

@Serializable
data class AuthInfo(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val isPremium: Boolean,
    val isAnonymous: Boolean,
    val remainingCredits: Short
)
