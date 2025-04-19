@file:OptIn(FlowPreview::class)

package com.burkido.auth.presentation.login

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.UserDataValidator
import com.burkido.core.domain.UserPreferences
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getServerErrorAsStringOrEmpty
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R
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
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDataValidator: UserDataValidator,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginState())
    val uiState: StateFlow<LoginState> = _uiState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.StartInputCollect -> startInputCollect()
            LoginAction.OnLoginClick -> onLoginClick()
            LoginAction.OnGoogleClick -> onGoogleClick()
            LoginAction.OnSignUpClick -> onSignUpClick()
            LoginAction.OnForgotPasswordClick -> onForgotPasswordClick()
            LoginAction.OnTogglePasswordVisibilityClick -> onTogglePasswordVisibilityClick()
            LoginAction.OnConsumeUserMessageEvent -> onConsumeUserMessageEvent()
            LoginAction.OnConsumeForgotPasswordNavigationEvent -> onConsumeForgotPasswordNavigationEvent()
            LoginAction.OnConsumeSignUpNavigationEvent -> onConsumeSignUpNavigationEvent()
            LoginAction.OnConsumeSuccessfulLoginNavigationEvent -> onConsumeSuccessfulLoginNavigationEvent()
        }
    }

    private fun startInputCollect() {
        viewModelScope.launch {
            combine(
                snapshotFlow { _uiState.value.emailState.text },
                snapshotFlow { _uiState.value.passwordState.text }
            ) { emailState, passwordState ->
                emailState to passwordState
            }
                .debounce(300)
                .collectLatest { (emailState, passwordState) ->
                    val isValidEmail = userDataValidator.isValidEmail(emailState.toString().trim())
                    val isValidPassword =
                        userDataValidator.validatePassword(passwordState.toString()).isValidPassword

                    _uiState.update { it.copy(isLoginEnabled = isValidEmail && isValidPassword) }
                }
        }
    }

    private fun onLoginClick() {
        _uiState.update { it.copy(isLoggingIn = true) }
        viewModelScope.launch {
            val email = _uiState.value.emailState.text.toString().trim()
            val password = _uiState.value.passwordState.text.toString()

            when (val result = authRepository.login(email, password)) {
                is Result.Success -> {
                    userPreferences.setStartDestination("HOME")
                    _uiState.update { it.copy(isLoggingIn = false, navigateToHome = true) }
                }

                is Result.Failure ->
                    _uiState.update { it.copy(isLoggingIn = false, userMessage = UiText.DynamicString(result.getServerErrorAsStringOrEmpty())) }
            }
        }
    }


    private fun onGoogleClick() {
        viewModelScope.launch {
            Timber.d("[Social Login - Google] Google login clicked")
            val googleLoginResult = authRepository.googleSignIn()

            if (googleLoginResult is Result.Failure) {
                Timber.d("[Social Login - Google] Google login failed: ${googleLoginResult.getServerErrorAsStringOrEmpty()}")
                _uiState.update { it.copy(userMessage = UiText.DynamicString(googleLoginResult.getServerErrorAsStringOrEmpty())) }
                return@launch
            }
            _uiState.update { it.copy(isLoggingIn = true) }

            val email = (googleLoginResult as Result.Success).data.email
            val loginResult = authRepository.loginOverGoogle(email)

            if (loginResult is Result.Success) {
                Timber.d("[Social Login - Google] User already exists, logging in")
                userPreferences.setStartDestination("HOME")
                _uiState.update { it.copy(isLoggingIn = false, navigateToHome = true) }
                return@launch
            }

            val registerResult = authRepository.registerOverGoogle(
                googleId = googleLoginResult.data.id,
                email = googleLoginResult.data.email,
                fullName = googleLoginResult.data.username,
                inviteCode = null,
                inviterId = null
            )

            if (registerResult is Result.Failure) {
                Timber.d("[Social Login - Google] User registration failed: ${registerResult.getServerErrorAsStringOrEmpty()}")
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        userMessage = UiText.DynamicString(registerResult.getServerErrorAsStringOrEmpty())
                    )
                }
                return@launch
            }

            val finalLoginResult = authRepository.loginOverGoogle(email)
            if (finalLoginResult is Result.Failure) {
                Timber.d("[Social Login - Google] Final login failed: ${finalLoginResult.getServerErrorAsStringOrEmpty()}")
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        userMessage = UiText.StringResource(R.string.google_login_failure)
                    )
                }
            } else {
                Timber.d("[Social Login - Google] User successfully logged in")
                userPreferences.setStartDestination("HOME")
                _uiState.update { it.copy(isLoggingIn = false, navigateToHome = true) }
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

    private fun onConsumeUserMessageEvent() {
        _uiState.update { it.copy(userMessage = UiText.Empty) }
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