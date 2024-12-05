@file:OptIn(FlowPreview::class)

package com.burkido.auth.presentation.login

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.UserDataValidator
import com.burkido.core.domain.result.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDataValidator: UserDataValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginState())
    val uiState: StateFlow<LoginState> = _uiState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.StartInputCollect -> {
                viewModelScope.launch {
                    startInputCollect()
                }
            }

            LoginAction.OnLoginClick -> onLoginClick()
            LoginAction.OnSignUpClick -> onSignUpClick()
            LoginAction.OnForgotPasswordClick -> onForgotPasswordClick()
            LoginAction.OnTogglePasswordVisibilityClick -> onTogglePasswordVisibilityClick()
            LoginAction.OnConsumeForgotPasswordNavigationEvent -> onConsumeForgotPasswordNavigationEvent()
            LoginAction.OnConsumeSignUpNavigationEvent -> onConsumeSignUpNavigationEvent()
            LoginAction.OnConsumeSuccessfulLoginNavigationEvent -> onConsumeSuccessfulLoginNavigationEvent()
        }
    }

    private suspend fun startInputCollect() {
        combine(
            snapshotFlow { _uiState.value.emailState.text },
            snapshotFlow { _uiState.value.passwordState.text }
        ) { emailState, passwordState ->
            emailState to passwordState
        }
            .debounce(300)
            .collectLatest { (emailState, passwordState) ->
                val isValidEmail = userDataValidator.isValidEmail(emailState.toString().trim())
                val isValidPassword = userDataValidator.validatePassword(passwordState.toString()).isValidPassword

                _uiState.update { it.copy(isLoginEnabled = isValidEmail && isValidPassword) }
            }
    }


    private fun onLoginClick() {
        _uiState.update { it.copy(isLoggingIn = true) }
        viewModelScope.launch {
            val email = _uiState.value.emailState.text.toString().trim()
            val password = _uiState.value.passwordState.text.toString()
            val response = authRepository.login(email, password)
            when (response) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            navigateToHome = true,
                        )
                    }
                }

                is Result.Failure -> {
                    _uiState.update { it.copy(isLoggingIn = false /*userMessage*/) }
                }
            }
        }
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
        _uiState.update { it.copy(navigateToHome = false) }
    }
}