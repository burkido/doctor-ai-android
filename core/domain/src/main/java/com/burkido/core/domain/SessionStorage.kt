package com.burkido.core.domain

import kotlinx.coroutines.flow.Flow

// TODO: Remove this and adapt to SecuredDatastoreProvider. This abstraction is unnecessary.
interface SessionStorage {
    val userDataStream: Flow<AuthInfo>
    suspend fun getAuthInfo(): AuthInfo?
    suspend fun setAuthInfo(authInfo: AuthInfo)
    suspend fun isUserLoggedIn(): Boolean
    suspend fun isPremium(): Boolean
    suspend fun remainingCredits(): Int
}