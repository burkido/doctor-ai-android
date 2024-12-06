@file:OptIn(FlowPreview::class)

package com.burkido.auth.presentation.register

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.UserDataValidator
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.Result
import com.burkido.presentation.ui.UiText
import com.burkido.presentation.ui.asUiText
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
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDataValidator: UserDataValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterState())
    val uiState: StateFlow<RegisterState> = _uiState.asStateFlow()

    fun onAction(action: RegisterAction) {
        when (action) {
            RegisterAction.StartInputCollect -> startInputCollect()
            RegisterAction.OnLoginClick -> onLoginClick()
            RegisterAction.OnTogglePasswordVisibilityClick -> onTogglePasswordVisibilityClick()
            RegisterAction.OnToggleConfirmPasswordVisibilityClick -> onToggleConfirmPasswordVisibilityClick()
            RegisterAction.OnRegisterClick -> onRegisterClick()
            RegisterAction.OnConsumeUserMessageEvent -> onConsumeUserMessageEvent()
            RegisterAction.OnConsumeLoginNavigationEvent -> onConsumeLoginNavigationEvent()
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

                    _uiState.update {
                        it.copy(
                            isRegisterEnabled = isValidEmail && passwordValidation.isValidPassword && passwordsMatch,
                            passwordValidationState = passwordValidation,
                            validEmail = isValidEmail,
                            passwordMatch = passwordsMatch
                        )
                    }
                }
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
        viewModelScope.launch {
            val email = _uiState.value.emailState.text.toString().trim()
            val password = _uiState.value.passwordState.text.toString()

            when (val result = authRepository.register(email, password)) {
                is Result.Success -> _uiState.update {
                    it.copy(navigateToLogin = true, isRegistering = false)
                }

                is Result.Failure -> _uiState.update {
                    val message = if (result.error == DataError.Network.CONFLICT) {
                        UiText.StringResource(R.string.email_already_regisered)
                    } else {
                        result.error.asUiText()
                    }
                    it.copy(userMessage = message, isRegistering = false)
                }
            }
        }
    }

    private fun onConsumeUserMessageEvent() {
        _uiState.update { it.copy(userMessage = UiText.Empty) }
    }

    private fun onConsumeLoginNavigationEvent() {
        _uiState.update { it.copy(navigateToLogin = false) }
    }
}