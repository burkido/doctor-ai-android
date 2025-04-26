package com.burkido.auth.presentation.forgotpassword

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.auth.presentation.icons.EmailIcon
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAILogo
import com.burkido.presentation.designsystem.components.MedicineAITextField
import com.burkido.presentation.designsystem.components.MedicineAITimerActionButton
import com.burkido.presentation.designsystem.components.background.GradientBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.medicineai.auth.presentation.R
import com.medicineai.core.analytics.TrackScreenViewEvent
import com.medicineai.core.analytics.LocalAnalyticsHelper

@Composable
fun ForgotPasswordRoute(
    onBackClick: () -> Unit,
    viewModel: ForgotPasswordViewModel = hiltViewModel()
) {
    TrackScreenViewEvent(screenName = "ForgotPassword")

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToBack },
        onEvent = onBackClick,
        onClear = { viewModel.onAction(ForgotPasswordAction.OnConsumeBackClick) }
    )

    ForgotPasswordScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun ForgotPasswordScreen(
    state: ForgotPasswordState,
    onAction: (ForgotPasswordAction) -> Unit
) {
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
            when (state) {
                is ForgotPasswordState.EmailNotSent -> {
                    EmailNotSent(
                        state = state,
                        onAction = onAction
                    )
                }

                is ForgotPasswordState.EmailSent -> EmailSent(
                    onAction = onAction
                )
            }
        }
    }
}

@Composable
private fun EmailNotSent(
    state: ForgotPasswordState.EmailNotSent,
    onAction: (ForgotPasswordAction) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val onSendEmailExplicitlyTriggered = {
        keyboardController?.hide()
        onAction(ForgotPasswordAction.OnSendClick)
    }

    Text(
        text = stringResource(id = R.string.forgot_password),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
    MedicineAITextField(
        state = state.emailState,
        startIcon = EmailIcon,
        endIcon = null,
        hint = stringResource(id = R.string.example_email),
        title = stringResource(id = R.string.email),
        modifier = Modifier.fillMaxWidth(),
        keyboardType = KeyboardType.Email,
        imeAction = ImeAction.Done,
        onKeyboardAction = {
            keyboardController?.hide()
            onAction(ForgotPasswordAction.OnSendClick)
        },
    )
    Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
    MedicineAIActionButton(
        text = stringResource(id = R.string.send),
        isLoading = state.isSending,
        enabled = state.validEmail,
        modifier = Modifier.fillMaxWidth(),
        onClick = { onSendEmailExplicitlyTriggered() },
    )
}

@Composable
private fun EmailSent(
    onAction: (ForgotPasswordAction) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MedicineAILogo(iconSize = 100.dp)
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
        Text(
            text = stringResource(id = R.string.check_your_email),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
        Text(
            text = stringResource(id = R.string.email_sent),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.xlarge))
        MedicineAITimerActionButton(
            initialTimerValue = RESEND_TIMER_IN_SECONDS,
            textWhenEnabledRes = R.string.resend_email,
            textWhenDisabledRes = R.string.resend_email_with_time,
            onClick = { onAction(ForgotPasswordAction.OnSendClick) },
        )
    }
}

private const val RESEND_TIMER_IN_SECONDS = 60

@PreviewLightDark
@Composable
fun ForgotPasswordEmailNotSentPreview() {
    MedicineAITheme {
        ForgotPasswordScreen(
            state = ForgotPasswordState.EmailNotSent(),
            onAction = {}
        )
    }
}

@PreviewLightDark
@Composable
fun ForgotPasswordEmailSentPreview() {
    MedicineAITheme {
        ForgotPasswordScreen(
            state = ForgotPasswordState.EmailSent(),
            onAction = {}
        )
    }
}