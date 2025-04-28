package com.burkido.core.data.userpreferences

import com.burkido.core.datastore.DatastoreKeys.DEFAULT_START_DESTINATION
import com.burkido.core.datastore.DatastoreKeys.IS_LOGGED_IN
import com.burkido.core.datastore.DatastoreKeys.START_DESTINATION
import com.burkido.core.datastore.DatastoreProvider
import com.burkido.core.domain.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DatastoreUserPreferences @Inject constructor(
    private val datastore: DatastoreProvider
) : UserPreferences {

    override suspend fun getStartDestination(): String {
        return datastore.readStringValue(START_DESTINATION, DEFAULT_START_DESTINATION)
    }

    override suspend fun setStartDestination(startDestination: String) {
        datastore.setValue(START_DESTINATION, startDestination)
    }

    override fun isLoggedInStream(): Flow<Boolean> {
        return datastore.readBooleanValueStream(IS_LOGGED_IN, false)
    }

    override suspend fun setLoggedIn(isLoggedIn: Boolean) {
        datastore.setValue(IS_LOGGED_IN, isLoggedIn)
    }
}