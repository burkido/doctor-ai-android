package com.burkido.core.datastore

import com.burkido.core.domain.AuthInfo
import kotlinx.coroutines.flow.Flow

interface SecureDatastoreProvider {
    suspend fun setValue(value: AuthInfo)
    suspend fun readValue(): AuthInfo
    fun readValueStream(): Flow<AuthInfo>
}