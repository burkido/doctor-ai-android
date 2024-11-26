package com.burkido.auth.presentation.setpassword

import androidx.compose.foundation.text.input.TextFieldState

data class SetPasswordState(
    val passwordState: TextFieldState = TextFieldState(),
    val isPasswordVisible: Boolean = false,
    val isSettingPassword: Boolean = false,
    val navigateToLogin: Boolean = false
)