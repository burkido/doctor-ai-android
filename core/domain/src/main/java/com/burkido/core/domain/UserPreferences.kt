package com.burkido.core.domain

interface UserPreferences {
    suspend fun getStartDestination(): String
    suspend fun setStartDestination(startDestination: String)
}