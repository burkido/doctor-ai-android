package com.burkido.core.datastore

import androidx.datastore.core.DataStore
import com.medicineai.core.datastoreproto.AuthInfoOuterClass.AuthInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.burkido.core.domain.AuthInfo as DomainAuthInfo

class SecureDatastoreProviderImpl @Inject constructor(
    private val dataStoreAuthInfo: DataStore<AuthInfo>,
) : SecureDatastoreProvider {

    override suspend fun setValue(value: DomainAuthInfo) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.toBuilder()
                .setAccessToken(value.accessToken)
                .setRefreshToken(value.refreshToken)
                .setUserId(value.userId)
                .setIsPremium(value.isPremium)
                .build()
        }
    }

    override suspend fun readValue(): DomainAuthInfo {
        return dataStoreAuthInfo.data.first().let {
            DomainAuthInfo(
                accessToken = it.accessToken,
                refreshToken = it.refreshToken,
                userId = it.userId,
                isPremium = it.isPremium
            )
        }
    }

    override fun readValueStream(): Flow<DomainAuthInfo> {
        return dataStoreAuthInfo.data.map {
            DomainAuthInfo(
                accessToken = it.accessToken,
                refreshToken = it.refreshToken,
                userId = it.userId,
                isPremium = it.isPremium
            )
        }
    }
}