package com.burkido.core.datastore

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SecureAuthDatastoreProviderImpl @Inject constructor(
    private val dataStoreAuthInfo: DataStore<AuthInfo>,
) : SecureAuthDatastoreProvider {

    override suspend fun setValue(value: AuthInfo) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.copy(
                accessToken = value.accessToken,
                refreshToken = value.refreshToken,
                userId = value.userId,
                isPremium = value.isPremium,
                isAnonymous = value.isAnonymous,
                remainingCredits = value.remainingCredits
            )
        }
    }

    override suspend fun readValue(): AuthInfo = dataStoreAuthInfo.data.first()

    override suspend fun setIsPremium(isPremium: Boolean) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.copy(isPremium = isPremium)
        }
    }

    override suspend fun setIsAnonymous(isAnonymous: Boolean) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.copy(isAnonymous = isAnonymous)
        }
    }

    override suspend fun setRemainingCredits(remainingCredits: Short) {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.copy(remainingCredits = remainingCredits)
        }
    }

    override suspend fun clear() {
        dataStoreAuthInfo.updateData { authInfo ->
            authInfo.copy(
                accessToken = "",
                refreshToken = "",
                userId = "",
                isPremium = false,
                isAnonymous = false,
                remainingCredits = 0
            )
        }
    }

    override fun readValueStream(): Flow<AuthInfo> {
        return dataStoreAuthInfo.data
    }

}