@file:OptIn(FlowPreview::class)

package com.burkido.auth.presentation.setpassword

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.UserDataValidator
import com.burkido.auth.presentation.extension.logPasswordResetAttempt
import com.burkido.auth.presentation.extension.logPasswordResetFailure
import com.burkido.auth.presentation.extension.logPasswordResetSuccess
import com.burkido.auth.presentation.extension.logTogglePasswordVisibility
import com.burkido.auth.presentation.setpassword.navigation.ResetPasswordRoute
import com.burkido.core.domain.orFallback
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
class SetPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDataValidator: UserDataValidator,
    private val logger: Logger,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val token = savedStateHandle.toRoute<ResetPasswordRoute>().token

    private val _uiState = MutableStateFlow(SetPasswordState())
    val uiState: StateFlow<SetPasswordState> = _uiState.asStateFlow()

    fun onAction(action: SetPasswordAction) {
        when (action) {
            SetPasswordAction.StartInputCollect -> startInputCollect()
            SetPasswordAction.OnTogglePasswordVisibilityClick -> onTogglePasswordVisibilityClick()
            SetPasswordAction.OnToggleConfirmPasswordVisibilityClick -> onToggleConfirmPasswordVisibilityClick()
            SetPasswordAction.OnSetPasswordClick -> onSetPasswordClick()
            SetPasswordAction.OnConsumeUserErrorMessageEvent -> onConsumeUserErrorMessageEvent()
            SetPasswordAction.OnConsumeUserSuccessMessageEvent -> onConsumeUserSuccessMessageEvent()
            SetPasswordAction.OnConsumeLoginNavigationEvent -> onConsumeLoginNavigationEvent()
        }
    }

    private fun startInputCollect() {
        viewModelScope.launch {
            combine(
                snapshotFlow { _uiState.value.passwordState.text },
                snapshotFlow { _uiState.value.passwordConfirmationState.text }
            ) { password, confirmPassword ->
                (password to confirmPassword)
            }
                .debounce(300)
                .collectLatest { (password, confirmPassword) ->
                    val passwordValidation = userDataValidator.validatePassword(password.toString())
                    val passwordsMatch = userDataValidator.passwordsMatch(
                        password.toString(),
                        confirmPassword.toString()
                    )
                    
                    _uiState.update {
                        it.copy(
                            passwordValidationState = passwordValidation,
                            passwordMatch = passwordsMatch
                        )
                    }
                }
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

    private fun onSetPasswordClick() {
        _uiState.update { it.copy(isSettingPassword = true) }
        viewModelScope.launch {
            val password = _uiState.value.passwordState.text.toString()
            
            // Log password reset attempt
            logger.logPasswordResetAttempt()
            
            when (val result = authRepository.resetPassword(token.orFallback("0"), password)) {
                is Result.Success -> {
                    // Log password reset success
                    logger.logPasswordResetSuccess()
                    _uiState.update { it.copy(
                        navigateToLogin = true,
                        isSettingPassword = false,
                        userErrorMessage = UiText.StringResource(R.string.password_successfully_updated)
                    ) }
                }

                is Result.Failure -> {
                    // Log password reset failure
                    val errorMessage = result.getServerErrorAsStringOrEmpty()
                    logger.logPasswordResetFailure(errorMessage)
                    _uiState.update {
                        it.copy(
                            userErrorMessage = UiText.DynamicString(errorMessage),
                            isSettingPassword = false
                        )
                    }
                }
            }
        }
    }

    private fun onConsumeUserErrorMessageEvent() {
        _uiState.update { it.copy(userErrorMessage = UiText.Empty) }
    }

    private fun onConsumeUserSuccessMessageEvent() {
        _uiState.update { it.copy(userSuccessMessage = UiText.Empty) }
    }

    private fun onConsumeLoginNavigationEvent() {
        _uiState.update { it.copy(navigateToLogin = false) }
    }
}