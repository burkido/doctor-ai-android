package com.burkido.home.domain

data class UserInfo(
    val id: String = "",
    val remainingCredits: Short = 0,
    val isPremium: Boolean = false,
    val isAnonymous: Boolean = false,
)
