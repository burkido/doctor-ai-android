package com.burkido.core.datastore

import com.burkido.core.model.AuthInfo
import kotlinx.coroutines.flow.Flow

interface SecureDatastoreProvider {
    suspend fun setValue(value: AuthInfo)
    suspend fun readValue(): AuthInfo
    fun readValueStream(): Flow<AuthInfo>
}