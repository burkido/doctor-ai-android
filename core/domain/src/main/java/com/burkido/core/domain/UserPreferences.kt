package com.burkido.core.domain

import kotlinx.coroutines.flow.Flow

// TODO: use instead core:datastore
interface UserPreferences {
    suspend fun getStartDestination(): String
    suspend fun setStartDestination(startDestination: String)
    fun isLoggedInStream(): Flow<Boolean>
    suspend fun setLoggedIn(isLoggedIn: Boolean)
}