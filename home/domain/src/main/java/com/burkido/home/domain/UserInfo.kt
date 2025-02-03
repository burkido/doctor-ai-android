package com.burkido.home.domain

data class UserInfo(
    val id: String = "",
    val remainingCredits: Int = 0,
    val isPremium: Boolean = false
)
