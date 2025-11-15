package com.burkido.auth.presentation.register

import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.auth.domain.PasswordValidationState
import com.burkido.presentation.ui.UiText

/**
 * Data class representing the state of the registration screen.
 *
 * @property inviterId The ID of the inviter, if any.
 * @property invitationCodeState The state of the invitation code text field.
 * @property emailState The state of the email text field.
 * @property passwordState The state of the password text field.
 * @property passwordConfirmationState The state of the password confirmation text field.
 * @property passwordValidationState The state of the password validation.
 * @property passwordMatch Flag indicating if the password matches the confirmation password.
 * @property validEmail Flag indicating if the email is valid.
 * @property isPasswordVisible Flag indicating if the password is visible.
 * @property isConfirmPasswordVisible Flag indicating if the password confirmation is visible.
 * @property isRegistering Flag indicating if the registration process is ongoing.
 * @property isRegisterEnabled Flag indicating if the register button is enabled.
 * @property userMessage The message to be displayed to the user.
 * @property navigateToVerification Flag indicating if navigation to the login screen should occur.
 * @property navigateToHome Flag indicating if navigation to the home screen should occur.
 */
data class RegisterState(
    val inviterId: String,
    val invitationCodeState: TextFieldState,
    val emailState: TextFieldState = TextFieldState(),
    val passwordState: TextFieldState = TextFieldState(),
    val passwordConfirmationState: TextFieldState = TextFieldState(),
    val passwordValidationState: PasswordValidationState = PasswordValidationState(),
    val passwordMatch: Boolean = false,
    val validEmail: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isRegistering: Boolean = false,
    val isRegisterEnabled: Boolean = false,
    // Events
    val userMessage: UiText = UiText.Empty,
    val navigateToLogin: Boolean = false,
    val navigateToVerification: Boolean = false,
    val navigateToHome: Boolean = false
)