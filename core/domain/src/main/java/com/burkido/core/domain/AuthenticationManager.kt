package com.burkido.core.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthenticationManager {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Valid)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun onUnauthorized() {
        _authState.value = AuthState.Invalid
    }

    fun resetState() {
        _authState.value = AuthState.Valid
    }
}

sealed class AuthState {
    data object Valid : AuthState()
    data object Invalid : AuthState()
}
