package com.burkido.core.data.session

import com.burkido.core.datastore.SecureDatastoreProvider
import com.burkido.core.domain.SessionStorage
import com.burkido.core.domain.AuthInfo
import javax.inject.Inject

class DatastoreSessionStorage @Inject constructor(
    private val secureDatastoreProvider: SecureDatastoreProvider
) : SessionStorage {

    override suspend fun getAuthInfo(): AuthInfo = secureDatastoreProvider.readValue()

    override suspend fun setAuthInfo(authInfo: AuthInfo) = secureDatastoreProvider.setValue(authInfo)

    override suspend fun isUserLoggedIn(): Boolean = try {
        getAuthInfo().accessToken.isNotEmpty()
    } catch (e: Exception) {
        false
    }

    override suspend fun isPremium(): Boolean = try {
        getAuthInfo().isPremium
    } catch (e: Exception) {
        false
    }
}