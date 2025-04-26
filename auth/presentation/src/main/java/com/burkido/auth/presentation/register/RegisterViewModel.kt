@file:OptIn(FlowPreview::class)

package com.burkido.auth.presentation.register

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.UserDataValidator
import com.burkido.auth.presentation.extension.logGoogleRegisterAttempt
import com.burkido.auth.presentation.extension.logGoogleRegisterFailure
import com.burkido.auth.presentation.extension.logGoogleRegisterSuccess
import com.burkido.auth.presentation.extension.logLoginFromRegisterClick
import com.burkido.auth.presentation.extension.logPasswordValidationChange
import com.burkido.auth.presentation.extension.logRegisterAttempt
import com.burkido.auth.presentation.extension.logRegisterFailure
import com.burkido.auth.presentation.extension.logRegisterSuccess
import com.burkido.auth.presentation.extension.logTogglePasswordVisibility
import com.burkido.auth.presentation.register.navigation.RegisterRoute
import com.burkido.core.domain.UserPreferences
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getServerErrorAsStringOrEmpty
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R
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
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDataValidator: UserDataValidator,
    private val userPreferences: UserPreferences,
    private val logger: Logger,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val inviterId = savedStateHandle.toRoute<RegisterRoute>().inviterId
    private val inviteCode = savedStateHandle.toRoute<RegisterRoute>().inviteCode

    private val _uiState = MutableStateFlow(
        RegisterState(
            invitationCodeState = TextFieldState(initialText = inviteCode.orEmpty()),
            inviterId = inviterId.orEmpty()
        )
    )
    val uiState: StateFlow<RegisterState> = _uiState.asStateFlow()

    fun onAction(action: RegisterAction) {
        when (action) {
            RegisterAction.StartInputCollect -> startInputCollect()
            RegisterAction.OnLoginClick -> onLoginClick()
            RegisterAction.OnGoogleClick -> onGoogleClick()
            RegisterAction.OnTogglePasswordVisibilityClick -> onTogglePasswordVisibilityClick()
            RegisterAction.OnToggleConfirmPasswordVisibilityClick -> onToggleConfirmPasswordVisibilityClick()
            RegisterAction.OnRegisterClick -> onRegisterClick()
            RegisterAction.OnConsumeUserMessageEvent -> onConsumeUserMessageEvent()
            RegisterAction.OnConsumeLoginNavigationEvent -> onConsumeLoginNavigationEvent()
            RegisterAction.OnConsumeHomeNavigationEvent -> onConsumeHomeNavigationEvent()
        }
    }

    private fun startInputCollect() {
        viewModelScope.launch {
            combine(
                snapshotFlow { _uiState.value.emailState.text },
                snapshotFlow { _uiState.value.passwordState.text },
                snapshotFlow { _uiState.value.passwordConfirmationState.text }
            ) { email, password, confirmPassword ->
                Triple(email, password, confirmPassword)
            }
                .debounce(300)
                .collectLatest { (email, password, confirmPassword) ->
                    val isValidEmail = userDataValidator.isValidEmail(email.toString())
                    val passwordValidation = userDataValidator.validatePassword(password.toString())
                    val passwordsMatch = userDataValidator.passwordsMatch(
                        password.toString(),
                        confirmPassword.toString()
                    )
                    
                    val wasRegisterEnabled = _uiState.value.isRegisterEnabled
                    val isRegisterEnabled = isValidEmail && passwordValidation.isValidPassword && passwordsMatch
                    
                    // Log password validation state changes
                    if (wasRegisterEnabled != isRegisterEnabled) {
                        logger.logPasswordValidationChange(isRegisterEnabled)
                    }

                    _uiState.update {
                        it.copy(
                            isRegisterEnabled = isRegisterEnabled,
                            passwordValidationState = passwordValidation,
                            validEmail = isValidEmail,
                            passwordMatch = passwordsMatch
                        )
                    }
                }
        }
    }

    private fun onLoginClick() {
        logger.logLoginFromRegisterClick()
        _uiState.update { it.copy(navigateToVerification = true) }
    }

    private fun onGoogleClick() {
        val hasInviteCode = _uiState.value.invitationCodeState.text.toString().trim().isNotEmpty()
        logger.logGoogleRegisterAttempt(hasInviteCode)
        
        viewModelScope.launch {
            val googleRegisterResult = authRepository.googleSignIn()

            // when can't get the account from google
            if (googleRegisterResult is Result.Failure) {
                val errorMessage = googleRegisterResult.getServerErrorAsStringOrEmpty()
                logger.logGoogleRegisterFailure(errorMessage, hasInviteCode)
                _uiState.update { it.copy(userMessage = UiText.DynamicString(errorMessage)) }
                return@launch
            }

            _uiState.update { it.copy(isRegistering = true) }

            val registerOverGoogleResult = authRepository.registerOverGoogle(
                googleId = (googleRegisterResult as Result.Success).data.id,
                email = googleRegisterResult.data.email,
                fullName = googleRegisterResult.data.username,
                inviteCode = _uiState.value.invitationCodeState.text.toString().trim(),
                inviterId = _uiState.value.inviterId
            )

            // when register failed somehow and user hasn't an account
            if (registerOverGoogleResult is Result.Failure) {
                val errorMessage = registerOverGoogleResult.getServerErrorAsStringOrEmpty()
                logger.logGoogleRegisterFailure(errorMessage, hasInviteCode)
                _uiState.update {
                    it.copy(
                        isRegistering = false,
                        userMessage = UiText.DynamicString(errorMessage)
                    )
                }
                return@launch
            }

            val loginOverGoogleResult = authRepository.loginOverGoogle(googleRegisterResult.data.id, googleRegisterResult.data.email, googleRegisterResult.data.username)

            if (loginOverGoogleResult is Result.Failure) {
                val errorMessage = loginOverGoogleResult.getServerErrorAsStringOrEmpty()
                logger.logGoogleRegisterFailure(errorMessage, hasInviteCode)
                _uiState.update {
                    it.copy(
                        isRegistering = false,
                        userMessage = UiText.StringResource(R.string.google_login_failure)
                    )
                }
                return@launch
            }

            // Registration and login successful
            logger.logGoogleRegisterSuccess(hasInviteCode)
            userPreferences.setStartDestination("HOME")
            _uiState.update { it.copy(isRegistering = false, navigateToHome = true) }
        }
    }

    private fun onTogglePasswordVisibilityClick() {
        val newVisibility = !_uiState.value.isPasswordVisible
        logger.logTogglePasswordVisibility(newVisibility)
        _uiState.update { it.copy(isPasswordVisible = newVisibility) }
    }

    private fun onToggleConfirmPasswordVisibilityClick() {
        val newVisibility = !_uiState.value.isConfirmPasswordVisible
        logger.logTogglePasswordVisibility(newVisibility)
        _uiState.update { it.copy(isConfirmPasswordVisible = newVisibility) }
    }

    private fun onRegisterClick() {
        _uiState.update { it.copy(isRegistering = true) }
        viewModelScope.launch {
            val email = _uiState.value.emailState.text.toString().trim()
            val password = _uiState.value.passwordState.text.toString()
            val invitationCode = _uiState.value.invitationCodeState.text.toString().trim()
            val inviterId = _uiState.value.inviterId
            val hasInviteCode = invitationCode.isNotEmpty()
            
            // Log register attempt
            logger.logRegisterAttempt(hasInviteCode)

            when (val result =
                authRepository.register(email, password, invitationCode, inviterId)) {
                is Result.Success -> {
                    // Log successful registration
                    logger.logRegisterSuccess(hasInviteCode)
                    _uiState.update {
                        it.copy(navigateToVerification = true, isRegistering = false)
                    }
                }

                is Result.Failure -> {
                    // Log registration failure
                    val errorMessage = result.getServerErrorAsStringOrEmpty()
                    logger.logRegisterFailure(errorMessage, hasInviteCode)
                    _uiState.update {
                        it.copy(
                            isRegistering = false,
                            userMessage = UiText.DynamicString(errorMessage)
                        )
                    }
                }
            }
        }
    }

    private fun onConsumeUserMessageEvent() {
        _uiState.update { it.copy(userMessage = UiText.Empty) }
    }

    private fun onConsumeLoginNavigationEvent() {
        _uiState.update { it.copy(navigateToVerification = false) }
    }

    private fun onConsumeHomeNavigationEvent() {
        _uiState.update { it.copy(navigateToHome = false) }
    }
}