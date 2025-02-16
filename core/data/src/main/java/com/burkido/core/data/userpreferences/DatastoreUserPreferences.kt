package com.burkido.core.data.userpreferences

import com.burkido.core.datastore.DatastoreProvider
import com.burkido.core.domain.UserPreferences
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

}

// TODO: move navigation into its own module and manage the routes over there

private const val START_DESTINATION = "start_destination"
// START DESTINATION ROUTES
private const val ONBOARDING = "onboarding"
private const val LOGIN = "login"
private const val HOME = "home"

private const val DEFAULT_START_DESTINATION = "onboarding"