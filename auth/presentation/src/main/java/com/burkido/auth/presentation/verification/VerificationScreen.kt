package com.burkido.auth.presentation.verification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.auth.presentation.verification.components.CodeResendDialog
import com.burkido.auth.presentation.verification.components.OtpTextField
import com.burkido.auth.presentation.verification.components.VerificationSuccessDialog
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIDialog
import com.burkido.presentation.designsystem.components.MedicineAIOutlinedActionButton
import com.burkido.presentation.designsystem.components.background.GradientBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.burkido.presentation.ui.HandleOneTimeEventContentWithTimedDialog
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R
import com.medicineai.core.analytics.TrackScreenViewEvent
import com.medicineai.core.analytics.LocalAnalyticsHelper

@Composable
fun VerificationScreen(
    onVerificationSuccess: () -> Unit,
    viewModel: VerificationViewModel = hiltViewModel(),
) {
    TrackScreenViewEvent(screenName = "Verification")

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val countdownState by viewModel.countdownSeconds.collectAsStateWithLifecycle()

    HandleOneTimeEventContentWithTimedDialog(
        state = state,
        shouldRender = { it.verificationSuccess },
        content = {
            VerificationSuccessDialog(
                onDismiss = {  }
            )
        },
        onTimerComplete = {
            onVerificationSuccess()
            viewModel.onAction(VerificationAction.OnConsumeSuccessVerification)
        }
    )

    HandleOneTimeEventContentWithTimedDialog(
        state = state,
        shouldRender = { it.resendSuccess },
        content = {
            CodeResendDialog(
                isLoading = state.isLoading,
                onDismiss = { viewModel.onAction(VerificationAction.OnConsumeSuccessResendCode) }
            )
        },
    )

    HandleOneTimeEventContent(
        state = state,
        shouldRender = { it.userMessage != UiText.Empty },
        content = {
            MedicineAIDialog(
                title = stringResource(id = R.string.error),
                onDismiss = { viewModel.onAction(VerificationAction.OnConsumeUserMessageEvent) },
                description = state.userMessage.asString(),
            )
        },
    )

    VerificationScreen(
        state = state,
        countdownState = countdownState,
        onAction = { viewModel.onAction(it) }
    )
}

@Composable
fun VerificationScreen(
    state: VerificationState,
    countdownState: Long,
    onAction: (VerificationAction) -> Unit
) {
    val logger = LocalAnalyticsHelper.current

    GradientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(MaterialTheme.spacing.medium),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.verification),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

                Text(
                    text = stringResource(R.string.verification_info),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                OtpTextField(
                    otpText = state.verificationCodeValue,
                    onOtpTextChanged = { onAction(VerificationAction.OtpTextChanged(it)) }
                )

                Text(
                    text = state.verificationCodeError.asString(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

                MedicineAIActionButton(
                    text = stringResource(R.string.verify),
                    onClick = { onAction(VerificationAction.Verify) },
                    isLoading = state.isLoading,
                    enabled = !state.isLoading && !state.isResendingOtp
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                ResendButton(
                    isResendingOtp = state.isResendingOtp,
                    countdownSeconds = countdownState,
                    onResendClick = { onAction(VerificationAction.Resend) }
                )
            }
        }
    }
}

@Composable
private fun ResendButton(
    isResendingOtp: Boolean,
    countdownSeconds: Long,
    modifier: Modifier = Modifier,
    onResendClick: () -> Unit
) {
    MedicineAIOutlinedActionButton(
        text = if (countdownSeconds > 0)
            stringResource(R.string.resend) + " (${countdownSeconds}s)"
        else stringResource(R.string.resend),
        onClick = onResendClick,
        isLoading = isResendingOtp,
        enabled = countdownSeconds == 0L && !isResendingOtp,
        modifier = modifier
    )
}

@PreviewLightDark
@Composable
private fun VerificationScreenPreview() {
    MedicineAITheme {
        VerificationScreen(
            state = VerificationState(),
            countdownState = 0L,
            onAction = {}
        )
    }
}
