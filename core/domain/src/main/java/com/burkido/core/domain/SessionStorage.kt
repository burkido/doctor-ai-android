package com.burkido.core.domain

interface SessionStorage {
    suspend fun getAuthInfo(): AuthInfo?
    suspend fun setAuthInfo(authInfo: AuthInfo)
    suspend fun isUserLoggedIn(): Boolean
    suspend fun isPremium(): Boolean
}