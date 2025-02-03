package com.burkido.auth.domain.model

data class User(
    val email: String,
    val isActive: Boolean,
    val isSuperuser: Boolean,
    val fullName: String,
    val credit: Int,
    val googleId: String?,
    val isPremium: Boolean,
    val id: String
)
