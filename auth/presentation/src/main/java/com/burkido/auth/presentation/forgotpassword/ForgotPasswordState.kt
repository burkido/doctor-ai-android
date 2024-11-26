package com.burkido.auth.presentation.forgotpassword

import androidx.compose.foundation.text.input.TextFieldState

sealed interface ForgotPasswordState {

    val navigateToBack: Boolean

    data class EmailNotSent(
        override val navigateToBack: Boolean = false,
        val emailState: TextFieldState = TextFieldState(),
        val isSending: Boolean = false
    ) : ForgotPasswordState

    data class EmailSent(
        override val navigateToBack: Boolean = false
    ) : ForgotPasswordState
}

data class ForgotPasswordViewModelState(
    val emailState: TextFieldState = TextFieldState(),
    val isSending: Boolean = false,
    val isEmailSent: Boolean = false,
    val navigateToBack: Boolean = false
) {
    fun toUiState(): ForgotPasswordState {
        return if (isEmailSent) {
            ForgotPasswordState.EmailSent(navigateToBack)
        } else {
            ForgotPasswordState.EmailNotSent(
                navigateToBack,
                emailState,
                isSending
            )
        }
    }
}