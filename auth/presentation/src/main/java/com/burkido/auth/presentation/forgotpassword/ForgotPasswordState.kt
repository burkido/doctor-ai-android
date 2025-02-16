package com.burkido.auth.presentation.forgotpassword

import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.presentation.ui.UiText

sealed interface ForgotPasswordState {

    val navigateToBack: Boolean

    data class EmailNotSent(
        val emailState: TextFieldState = TextFieldState(),
        val validEmail: Boolean = false,
        val isSending: Boolean = false,
        // Events
        val userMessage: UiText = UiText.Empty,
        override val navigateToBack: Boolean = false,
    ) : ForgotPasswordState

    data class EmailSent(
        override val navigateToBack: Boolean = false
    ) : ForgotPasswordState
}

data class ForgotPasswordViewModelState(
    val emailState: TextFieldState = TextFieldState(),
    val validEmail: Boolean = false,
    val isSending: Boolean = false,
    val isEmailSent: Boolean = false,
    // Events
    val userMessage: UiText = UiText.Empty,
    val navigateToBack: Boolean = false,
) {
    fun toUiState(): ForgotPasswordState {
        return if (isEmailSent) {
            ForgotPasswordState.EmailSent(navigateToBack)
        } else {
            ForgotPasswordState.EmailNotSent(
                emailState = emailState,
                validEmail = validEmail,
                isSending = isSending,
                userMessage = userMessage,
                navigateToBack = navigateToBack
            )
        }
    }
}