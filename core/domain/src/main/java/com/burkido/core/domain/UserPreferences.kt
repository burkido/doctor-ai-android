package com.burkido.core.domain

import kotlinx.coroutines.flow.Flow

interface UserPreferences {
    suspend fun getStartDestination(): String
    suspend fun setStartDestination(startDestination: String)
    fun isLoggedInStream(): Flow<Boolean>
    suspend fun setLoggedIn(isLoggedIn: Boolean)
}