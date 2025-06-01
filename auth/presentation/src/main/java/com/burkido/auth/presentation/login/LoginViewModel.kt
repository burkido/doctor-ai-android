@file:OptIn(FlowPreview::class)

package com.burkido.auth.presentation.login

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.UserDataValidator
import com.burkido.auth.presentation.extension.logAnonymousSignInAttempt
import com.burkido.auth.presentation.extension.logAnonymousSignInFailure
import com.burkido.auth.presentation.extension.logAnonymousSignInSuccess
import com.burkido.auth.presentation.extension.logForgotPasswordClick
import com.burkido.auth.presentation.extension.logGoogleSignInAttempt
import com.burkido.auth.presentation.extension.logGoogleSignInFailure
import com.burkido.auth.presentation.extension.logGoogleSignInSuccess
import com.burkido.auth.presentation.extension.logLoginAttempt
import com.burkido.auth.presentation.extension.logLoginFailure
import com.burkido.auth.presentation.extension.logLoginSuccess
import com.burkido.auth.presentation.extension.logSignUpClick
import com.burkido.auth.presentation.extension.logTogglePasswordVisibility
import com.burkido.core.domain.UserPreferences
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getServerErrorAsStringOrEmpty
import com.burkido.presentation.ui.UiText
import com.medicineai.core.analytics.Logger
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
    private val userPreferences: UserPreferences,
    private val logger: Logger
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginState())
    val uiState: StateFlow<LoginState> = _uiState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.StartInputCollect -> startInputCollect()
            LoginAction.OnLoginClick -> onLoginClick()
            LoginAction.OnGoogleClick -> onGoogleClick()
            LoginAction.OnAnonymousClick -> onAnonymousClick()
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

            logger.logLoginAttempt()

            when (val result = authRepository.login(email, password)) {
                is Result.Success -> {
                    logger.logLoginSuccess()
                    userPreferences.setStartDestination("HOME")
                    _uiState.update { it.copy(isLoggingIn = false, navigateToHome = true) }
                }

                is Result.Failure -> {
                    val errorMessage = result.getServerErrorAsStringOrEmpty()
                    logger.logLoginFailure(errorMessage)
                    _uiState.update { it.copy(isLoggingIn = false, userMessage = UiText.DynamicString(errorMessage)) }
                }
            }
        }
    }

    private fun onGoogleClick() {
        viewModelScope.launch {
            logger.logGoogleSignInAttempt()
            
            val googleLoginResult = authRepository.googleSignIn()

            if (googleLoginResult is Result.Failure) {
                val errorMessage = googleLoginResult.getServerErrorAsStringOrEmpty()
                logger.logGoogleSignInFailure(errorMessage)
                _uiState.update { it.copy(userMessage = UiText.DynamicString(errorMessage)) }
                return@launch
            }
            _uiState.update { it.copy(isGoogleLoading = true) }

            val googleLoginData = (googleLoginResult as Result.Success).data
            val loginResult = authRepository.loginOverGoogle(googleLoginData.id, googleLoginData.email, googleLoginData.username)

            if (loginResult is Result.Success) {
                logger.logGoogleSignInSuccess()
                userPreferences.setStartDestination("HOME")
                _uiState.update { it.copy(isGoogleLoading = false, navigateToHome = true) }
                return@launch
            }
            
            val errorMessage = (loginResult as Result.Failure).getServerErrorAsStringOrEmpty()
            logger.logGoogleSignInFailure(errorMessage)
            _uiState.update { 
                it.copy(
                    isGoogleLoading = false, 
                    userMessage = UiText.DynamicString(errorMessage)
                ) 
            }
        }
    }

    private fun onAnonymousClick() {
        viewModelScope.launch {
            logger.logAnonymousSignInAttempt()
            
            _uiState.update { it.copy(isAnonymousLoading = true) }

            when (val result = authRepository.anonymousLogin()) {
                is Result.Success -> {
                    logger.logAnonymousSignInSuccess()
                    userPreferences.setStartDestination("HOME")
                    _uiState.update { it.copy(isAnonymousLoading = false, navigateToHome = true) }
                }

                is Result.Failure -> {
                    val errorMessage = result.getServerErrorAsStringOrEmpty()
                    logger.logAnonymousSignInFailure(errorMessage)
                    _uiState.update { 
                        it.copy(
                            isAnonymousLoading = false, 
                            userMessage = UiText.DynamicString(errorMessage)
                        ) 
                    }
                }
            }
        }
    }

    private fun onSignUpClick() {
        logger.logSignUpClick()
        _uiState.update { it.copy(navigateToSignUp = true) }
    }

    private fun onForgotPasswordClick() {
        logger.logForgotPasswordClick()
        _uiState.update { it.copy(navigateToForgotPassword = true) }
    }

    private fun onTogglePasswordVisibilityClick() {
        val newVisibility = !_uiState.value.isPasswordVisible
        logger.logTogglePasswordVisibility(newVisibility)
        _uiState.update { it.copy(isPasswordVisible = newVisibility) }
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