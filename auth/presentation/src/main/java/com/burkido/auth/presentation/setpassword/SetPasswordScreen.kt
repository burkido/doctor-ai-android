package com.burkido.auth.presentation.setpassword

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.auth.domain.UserDataValidator
import com.burkido.auth.presentation.components.MedicineAIPasswordTextField
import com.burkido.auth.presentation.register.components.PasswordRequirement
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIDialog
import com.burkido.presentation.designsystem.components.background.GradientBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.burkido.presentation.ui.HandleOneTimeEventContentWithTimedDialog
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R

@Composable
fun SetPasswordRoute(
    onSetPasswordSuccessfully: () -> Unit,
    viewModel: SetPasswordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onAction(SetPasswordAction.StartInputCollect)
    }

    HandleOneTimeEvent(
        state = state,
        condition = { state.navigateToLogin },
        onEvent = onSetPasswordSuccessfully,
        onClear = { viewModel.onAction(SetPasswordAction.OnConsumeLoginNavigationEvent) }
    )

    HandleOneTimeEventContentWithTimedDialog(
        state = state.userSuccessMessage,
        shouldRender = { it != UiText.Empty },
        durationMillis = 2000,
        content = {
            MedicineAIDialog(
                title = stringResource(id = R.string.success),
                onDismiss = { viewModel.onAction(SetPasswordAction.OnConsumeUserSuccessMessageEvent) },
                description = state.userSuccessMessage.asString(),
            )
        }
    )

    HandleOneTimeEventContent(
        state = state.userErrorMessage,
        shouldRender = { it != UiText.Empty },
        content = {
            MedicineAIDialog(
                title = stringResource(id = R.string.error),
                onDismiss = { viewModel.onAction(SetPasswordAction.OnConsumeUserErrorMessageEvent) },
                description = state.userErrorMessage.asString(),
                properties = DialogProperties(dismissOnClickOutside = false)
            )
        }
    )

    SetPasswordScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun SetPasswordScreen(
    state: SetPasswordState,
    onAction: (SetPasswordAction) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val confirmPasswordFocusRequester = remember { FocusRequester() }
    
    val onSetPasswordExplicitlyTriggered = {
        keyboardController?.hide()
        onAction(SetPasswordAction.OnSetPasswordClick)
    }
    
    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = MaterialTheme.spacing.medium,
                    vertical = MaterialTheme.spacing.xlarge
                )
                .padding(top = MaterialTheme.spacing.medium),
        ) {
            Text(
                text = stringResource(id = R.string.enter_your_password),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
            MedicineAIPasswordTextField(
                state = state.passwordState,
                isPasswordVisible = state.isPasswordVisible,
                onTogglePasswordVisibility = { onAction(SetPasswordAction.OnTogglePasswordVisibilityClick) },
                hint = stringResource(id = R.string.password),
                title = stringResource(id = R.string.password),
                modifier = Modifier.fillMaxWidth(),
                onKeyboardAction = { confirmPasswordFocusRequester.requestFocus() }
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            MedicineAIPasswordTextField(
                state = state.passwordConfirmationState,
                isPasswordVisible = state.isConfirmPasswordVisible,
                onTogglePasswordVisibility = { onAction(SetPasswordAction.OnToggleConfirmPasswordVisibilityClick) },
                hint = stringResource(id = R.string.password_confirm),
                title = stringResource(id = R.string.password_confirm),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(confirmPasswordFocusRequester),
                onKeyboardAction = {
                    if (state.passwordValidationState.isValidPassword) {
                        onSetPasswordExplicitlyTriggered()
                    }
                }
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            PasswordRequirement(
                text = stringResource(
                    id = R.string.at_least_x_characters,
                    UserDataValidator.MIN_PASSWORD_LENGTH
                ),
                isValid = state.passwordValidationState.hasMinLength
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            PasswordRequirement(
                text = stringResource(id = R.string.at_least_one_number),
                isValid = state.passwordValidationState.hasNumber
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            PasswordRequirement(
                text = stringResource(id = R.string.contains_lowercase_char),
                isValid = state.passwordValidationState.hasLowerCase
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            PasswordRequirement(
                text = stringResource(id = R.string.contains_uppercase_char),
                isValid = state.passwordValidationState.hasUpperCase
            )
            PasswordRequirement(
                text = stringResource(id = R.string.passwords_match),
                isValid = state.passwordMatch
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
            MedicineAIActionButton(
                text = stringResource(id = R.string.confirm),
                isLoading = state.isSettingPassword,
                enabled = state.passwordValidationState.isValidPassword,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSetPasswordExplicitlyTriggered() }
            )
        }
    }
}

@PreviewLightDark
@Composable
fun SetPasswordPreview() {
    MedicineAITheme {
        SetPasswordScreen(
            state = SetPasswordState(),
            onAction = {}
        )
    }
}
