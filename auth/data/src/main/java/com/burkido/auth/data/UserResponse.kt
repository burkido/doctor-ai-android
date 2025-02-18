package com.burkido.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserNetwork(
    val id: String,
    val email: String,
    @SerialName("is_active")
    val isActive: Boolean,
    @SerialName("is_superuser")
    val isSuperuser: Boolean,
    val credit: Int,
    @SerialName("google_id")
    val googleId: String?,
    @SerialName("is_premium")
    val isPremium: Boolean
)
