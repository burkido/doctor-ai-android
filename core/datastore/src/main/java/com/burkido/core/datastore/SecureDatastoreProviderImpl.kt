package com.burkido.core.datastore

import androidx.datastore.core.DataStore
import com.medicineai.core.datastoreproto.AuthInfoOuterClass.AuthInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SecureDatastoreProviderImpl @Inject constructor(
    private val dataStoreAuthInfo: DataStore<AuthInfo>,
) : SecureDatastoreProvider {

    override suspend fun setValue(key: String, value: AuthInfo) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.toBuilder()
                .setAccessToken(value.accessToken)
                .setRefreshToken(value.refreshToken)
                .build()
        }
    }

    override suspend fun readValue(key: String): AuthInfo = dataStoreAuthInfo.data.first()

    override fun readValueStream(key: String): Flow<AuthInfo> = dataStoreAuthInfo.data
}