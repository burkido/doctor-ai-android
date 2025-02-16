package com.burkido.core.datastore

import androidx.datastore.core.DataStore
import com.medicineai.core.datastoreproto.AuthInfoOuterClass.AuthInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.burkido.core.domain.AuthInfo as AuthInfoDomain

// TODO: Think about making this a DataSource
class SecureDatastoreProviderImpl @Inject constructor(
    private val dataStoreAuthInfo: DataStore<AuthInfo>,
) : SecureDatastoreProvider {

    override suspend fun setValue(value: AuthInfoDomain) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.toBuilder()
                .setAccessToken(value.accessToken)
                .setRefreshToken(value.refreshToken)
                .setUserId(value.userId)
                .setIsPremium(value.isPremium)
                .build()
        }
    }

    override suspend fun readValue(): AuthInfoDomain {
        return dataStoreAuthInfo.data.first().let {
            AuthInfoDomain(
                accessToken = it.accessToken,
                refreshToken = it.refreshToken,
                userId = it.userId,
                isPremium = it.isPremium,
                remainingCredits = it.remainingCredits
            )
        }
    }

    override suspend fun setIsPremium(isPremium: Boolean) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.toBuilder()
                .setIsPremium(isPremium)
                .build()
        }
    }

    override suspend fun setRemainingCredits(remainingCredits: Int) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.toBuilder()
                .setRemainingCredits(remainingCredits)
                .build()
        }
    }

    override fun readValueStream(): Flow<AuthInfoDomain> {
        return dataStoreAuthInfo.data.map {
            AuthInfoDomain(
                accessToken = it.accessToken,
                refreshToken = it.refreshToken,
                userId = it.userId,
                isPremium = it.isPremium,
                remainingCredits = it.remainingCredits
            )
        }
    }
}