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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.auth.presentation.verification.components.CodeResendDialog
import com.burkido.auth.presentation.verification.components.OtpTextField
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIDialog
import com.burkido.presentation.designsystem.components.MedicineAIOutlinedActionButton
import com.burkido.presentation.designsystem.components.background.GradientBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.burkido.presentation.ui.HandleOneTimeEventContentWithTimedDialog
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R

@Composable
fun VerificationScreen(
    viewModel: VerificationViewModel = hiltViewModel(),
    onVerificationSuccess: () -> Unit
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val countdownSeconds by viewModel.countdownSeconds.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state,
        condition = { it.verificationSuccess },
        onEvent = { onVerificationSuccess() },
        onClear = { viewModel.onAction(VerificationAction.OnConsumeSuccessVerification) }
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

    VerificationContent(
        state = state,
        countdownSeconds = countdownSeconds,
        onAction = { viewModel.onAction(it) }
    )
}

@Composable
private fun VerificationContent(
    state: VerificationState,
    countdownSeconds: Long,
    onAction: (VerificationAction) -> Unit
) {
    GradientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Verification",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

                Text(
                    text = "Please check your email for the OTP code and enter it below",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                OtpTextField(
                    otpText = state.otpValue,
                    onOtpTextChanged = { onAction(VerificationAction.OtpTextChanged(it)) }
                )

                Text(
                    text = state.otpError.asString(),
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
                    countdownSeconds = countdownSeconds,
                    onResendClick = { onAction(VerificationAction.Resend) }
                )
            }
        }
    }
}

@Composable
fun ResendButton(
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

@Preview
@Composable
private fun VerificationScreenPreview() {
    MedicineAITheme {
        VerificationScreen(onVerificationSuccess = {})
    }
}