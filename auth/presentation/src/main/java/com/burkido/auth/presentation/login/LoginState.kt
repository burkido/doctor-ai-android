package com.burkido.auth.presentation.login

import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.presentation.ui.UiText

/**
 * Represents the state of the login screen.
 * @property emailState The state of the email text field.
 * @property passwordState The state of the password text field.
 * @property isPasswordVisible Indicates whether the password is visible.
 * @property isLoginEnabled Indicates whether the login validation has passed.
 * @property isLoggingIn Indicates whether a login attempt is in progress.
 * @property isGoogleLoading Indicates whether a Google sign-in attempt is in progress.
 * @property isAnonymousLoading Indicates whether an anonymous login attempt is in progress.
 * @property navigateToHome Indicates whether the login attempt was successful. This is used to trigger a side effect for navigating home screen.
 * @property navigateToSignUp Event for navigating to the register screen.
 * @property navigateToForgotPassword Event for navigating to the forgot password screen.
 */
data class LoginState(
    val emailState: TextFieldState = TextFieldState(),
    val passwordState: TextFieldState = TextFieldState(),
    val isPasswordVisible: Boolean = false,
    val isLoginEnabled: Boolean = false,
    val isLoggingIn: Boolean = false,
    val isGoogleLoading: Boolean = false,
    val isAnonymousLoading: Boolean = false,
    // Events
    val userMessage: UiText = UiText.Empty,
    val navigateToHome: Boolean = false,
    val navigateToSignUp: Boolean = false,
    val navigateToForgotPassword: Boolean = false
) {
    val isAnyButtonLoading: Boolean
        get() = isLoggingIn || isGoogleLoading || isAnonymousLoading
}