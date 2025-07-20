package com.burkido.core.datastore

import kotlinx.coroutines.flow.Flow

interface SecureAuthDatastoreProvider {
    suspend fun setValue(value: AuthInfo)
    suspend fun readValue(): AuthInfo
    suspend fun setIsPremium(isPremium: Boolean)
    suspend fun setIsAnonymous(isAnonymous: Boolean)
    suspend fun setRemainingCredits(remainingCredits: Short)
    suspend fun clear()
    fun readValueStream(): Flow<AuthInfo>
}