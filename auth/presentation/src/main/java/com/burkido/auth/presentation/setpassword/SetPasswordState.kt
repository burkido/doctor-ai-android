package com.burkido.auth.presentation.setpassword

import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.auth.domain.PasswordValidationState
import com.burkido.presentation.ui.UiText

data class SetPasswordState(
    val passwordState: TextFieldState = TextFieldState(),
    val passwordConfirmationState: TextFieldState = TextFieldState(),
    val passwordValidationState: PasswordValidationState = PasswordValidationState(),
    val passwordMatch: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isSettingPassword: Boolean = false,
    // Events
    val userSuccessMessage: UiText = UiText.Empty,
    val userErrorMessage: UiText = UiText.Empty,
    val navigateToLogin: Boolean = false
)