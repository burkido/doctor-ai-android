package com.burkido.auth.presentation.register

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(

) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterState())
    val uiState: StateFlow<RegisterState> = _uiState.asStateFlow()

    fun onAction(action: RegisterAction) {
        when (action) {
            RegisterAction.OnLoginClick -> onLoginClick()
            RegisterAction.OnTogglePasswordVisibilityClick -> onTogglePasswordVisibilityClick()
            RegisterAction.OnToggleConfirmPasswordVisibilityClick -> onToggleConfirmPasswordVisibilityClick()
            RegisterAction.OnRegisterClick -> onRegisterClick()
            RegisterAction.OnConsumeLoginNavigationEvent -> onConsumeLoginNavigationEvent()
            RegisterAction.OnConsumeRegistrationEvent -> onConsumeRegistrationEvent()
        }
    }

    private fun onLoginClick() {
        _uiState.update { it.copy(navigateToLogin = true) }
    }

    private fun onTogglePasswordVisibilityClick() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    private fun onToggleConfirmPasswordVisibilityClick() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    private fun onRegisterClick() {
        _uiState.update { it.copy(isRegistering = true) }
        // ...
    }

    private fun onConsumeLoginNavigationEvent() {
        _uiState.update { it.copy(navigateToLogin = false) }
    }

    private fun onConsumeRegistrationEvent() {
        _uiState.update { it.copy(navigateToLogin = false) }
    }
}