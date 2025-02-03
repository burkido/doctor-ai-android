package com.burkido.core.datastore

import com.burkido.core.domain.AuthInfo
import kotlinx.coroutines.flow.Flow

interface SecureDatastoreProvider {
    suspend fun setValue(value: AuthInfo)
    suspend fun readValue(): AuthInfo
    suspend fun setIsPremium(isPremium: Boolean)
    suspend fun setRemainingCredits(remainingCredits: Int)
    fun readValueStream(): Flow<AuthInfo>
}