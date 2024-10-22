package com.burkido.core.datastore

import com.medicineai.core.datastoreproto.AuthInfoOuterClass.AuthInfo
import kotlinx.coroutines.flow.Flow

interface SecureDatastoreProvider {
    suspend fun setValue(key: String, value: AuthInfo)
    suspend fun readValue(key: String): AuthInfo
    fun readValueStream(key: String): Flow<AuthInfo>
}