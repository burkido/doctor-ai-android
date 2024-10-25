package com.burkido.core.domain

import com.burkido.core.model.AuthInfo

interface SessionStorage {
    suspend fun getAuthInfo(): AuthInfo?
    suspend fun setAuthInfo(authInfo: AuthInfo)
    suspend fun isUserLoggedIn(): Boolean
}