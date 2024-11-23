package com.burkido.auth.presentation.login

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(

) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginState())
    val uiState: StateFlow<LoginState> = _uiState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.OnLoginClick -> onLoginClick()
            LoginAction.OnSignUpClick -> onSignUpClick()
            LoginAction.OnForgotPasswordClick -> onForgotPasswordClick()
            LoginAction.OnTogglePasswordVisibilityClick -> onTogglePasswordVisibilityClick()
            LoginAction.OnConsumeForgotPasswordNavigationEvent -> onConsumeForgotPasswordNavigationEvent()
            LoginAction.OnConsumeSignUpNavigationEvent -> onConsumeSignUpNavigationEvent()
            LoginAction.OnConsumeSuccessfulLoginNavigationEvent -> onConsumeSuccessfulLoginNavigationEvent()
        }
    }


    private fun onLoginClick() {
        _uiState.update { it.copy(isLoggingIn = true) }
    }

    private fun onSignUpClick() {
        _uiState.update { it.copy(navigateToSignUp = true) }
    }

    private fun onForgotPasswordClick() {
        _uiState.update { it.copy(navigateToForgotPassword = true) }
    }

    private fun onTogglePasswordVisibilityClick() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    private fun onConsumeForgotPasswordNavigationEvent() {
        _uiState.update { it.copy(navigateToForgotPassword = false) }
    }

    private fun onConsumeSignUpNavigationEvent() {
        _uiState.update { it.copy(navigateToSignUp = false) }
    }

    private fun onConsumeSuccessfulLoginNavigationEvent() {
        _uiState.update { it.copy(isLoginSuccessful = false) }
    }
}