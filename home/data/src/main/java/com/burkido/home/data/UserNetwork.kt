package com.burkido.home.data

import com.burkido.home.domain.UserInfo

data class UserNetwork(
    val email: String,
    val isActive: Boolean,
    val isSuperuser: Boolean,
    val fullName: String,
    val credit: Int,
    val googleId: String?,
    val isPremium: Boolean,
    val id: String
)

fun UserNetwork.toDomain() = UserInfo(
    id = id,
    remainingCredits = credit,
    isPremium = isPremium
)