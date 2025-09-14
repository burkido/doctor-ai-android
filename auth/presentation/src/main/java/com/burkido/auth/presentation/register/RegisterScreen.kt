package com.burkido.auth.presentation.register

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.input.TextFieldState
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.auth.domain.UserDataValidator
import com.burkido.auth.presentation.components.MedicineAIPasswordTextField
import com.burkido.auth.presentation.extension.logLoginFromRegisterClick
import com.burkido.auth.presentation.icons.EmailIcon
import com.burkido.auth.presentation.register.components.GoogleAuthenticationButton
import com.burkido.auth.presentation.register.components.PasswordRequirement
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIDialog
import com.burkido.presentation.designsystem.components.MedicineAITextField
import com.burkido.presentation.designsystem.components.background.GradientBackground
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R
import com.medicineai.core.analytics.LocalAnalyticsHelper
import com.medicineai.core.analytics.TrackScreenViewEvent

@Composable
fun RegisterRoute(
    onNavigateToLogin: () -> Unit,
    onNavigateToVerification: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    TrackScreenViewEvent(screenName = "Register")

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onAction(RegisterAction.StartInputCollect)
    }

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToLogin },
        onEvent = onNavigateToLogin,
        onClear = { viewModel.onAction(RegisterAction.OnConsumeLoginNavigationEvent) }
    )

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToVerification },
        onEvent = onNavigateToVerification,
        onClear = { viewModel.onAction(RegisterAction.OnConsumeVerificationNavigationEvent) }
    )

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToHome },
        onEvent = onNavigateToHome,
        onClear = { viewModel.onAction(RegisterAction.OnConsumeHomeNavigationEvent) }
    )

    HandleOneTimeEventContent(
        state = state,
        shouldRender = { it.userMessage != UiText.Empty },
        content = {
            MedicineAIDialog(
                title = stringResource(id = R.string.error),
                onDismiss = { viewModel.onAction(RegisterAction.OnConsumeUserMessageEvent) },
                description = state.userMessage.asString(),
            )
        },
    )

    RegisterScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun RegisterScreen(
    state: RegisterState,
    onAction: (RegisterAction) -> Unit,
) {
    val logger = LocalAnalyticsHelper.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    val onRegisterExplicitlyTriggered = {
        keyboardController?.hide()
        onAction(RegisterAction.OnRegisterClick)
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
                text = stringResource(id = R.string.new_account),
                style = MaterialTheme.typography.headlineMedium
            )
            val annotatedString = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    append(stringResource(id = R.string.already_have_an_account) + " ")
                    pushStringAnnotation(
                        tag = "clickable_text",
                        annotation = stringResource(id = R.string.login)
                    )
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                        )
                    ) {
                        append(stringResource(id = R.string.login))
                    }
                }
            }
            ClickableText(
                text = annotatedString,
                onClick = { offset ->
                    annotatedString.getStringAnnotations(
                        tag = "clickable_text",
                        start = offset,
                        end = offset
                    ).firstOrNull()?.let {
                        logger.logLoginFromRegisterClick()
                        onAction(RegisterAction.OnLoginClick)
                    }
                }
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            if (state.invitationCodeState.text.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.invited_title),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
                MedicineAITextField(
                    state = state.invitationCodeState,
                    startIcon = BoltIcon,
                    endIcon = null,
                    hint = stringResource(id = R.string.example_invite_code),
                    title = stringResource(id = R.string.invite_code),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                )
            }
            MedicineAITextField(
                state = state.emailState,
                startIcon = EmailIcon,
                endIcon = null,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                hint = stringResource(R.string.example_email),
                title = stringResource(R.string.email),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            MedicineAIPasswordTextField(
                state = state.passwordState,
                isPasswordVisible = state.isPasswordVisible,
                onTogglePasswordVisibility = { onAction(RegisterAction.OnTogglePasswordVisibilityClick) },
                hint = stringResource(id = R.string.password),
                title = stringResource(id = R.string.password),
                modifier = Modifier.fillMaxWidth(),
                onKeyboardAction = { focusRequester.requestFocus() }
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            MedicineAIPasswordTextField(
                state = state.passwordConfirmationState,
                isPasswordVisible = state.isConfirmPasswordVisible,
                onTogglePasswordVisibility = { onAction(RegisterAction.OnToggleConfirmPasswordVisibilityClick) },
                hint = stringResource(id = R.string.password_confirm),
                title = stringResource(id = R.string.password_confirm),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                onKeyboardAction = {
                    if (state.isRegisterEnabled) {
                        onRegisterExplicitlyTriggered()
                    }
                }
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            PasswordRequirement(
                text = stringResource(id = R.string.valid_email),
                isValid = state.validEmail
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            PasswordRequirement(
                text = stringResource(id = R.string.passwords_match),
                isValid = state.passwordMatch
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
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
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
            MedicineAIActionButton(
                text = stringResource(id = R.string.register),
                isLoading = state.isRegistering,
                enabled = state.isRegisterEnabled,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onRegisterExplicitlyTriggered() },
            )
            GoogleAuthenticationButton(
                text = stringResource(id = R.string.sign_up_with_google),
                enabled = !state.isRegistering,
                onClick = { onAction(RegisterAction.OnGoogleClick) },
                modifier = Modifier
                    .padding(top = MaterialTheme.spacing.medium)
                    .fillMaxWidth()
            )
        }
    }
}

@PreviewLightDark
@Composable
fun RegisterScreenPreview() {
    MedicineAITheme {
        RegisterScreen(
            state = RegisterState(
                inviterId = "1111-2222-3333-4444",
                invitationCodeState = TextFieldState(),
                isRegisterEnabled = true
            ),
            onAction = {}
        )
    }
}