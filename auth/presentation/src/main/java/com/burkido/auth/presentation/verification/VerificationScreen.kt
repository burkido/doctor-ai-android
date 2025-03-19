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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.auth.presentation.verification.components.CountDownTimerWrapper
import com.burkido.auth.presentation.verification.components.OtpTextField
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIDialog
import com.burkido.presentation.designsystem.components.MedicineAIOutlinedActionButton
import com.burkido.presentation.designsystem.components.background.GradientBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R

@Composable
fun VerificationScreen(
    viewModel: VerificationViewModel = hiltViewModel(),
    onVerificationSuccess: () -> Unit
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.verificationSuccess) {
        if (state.verificationSuccess) {
            onVerificationSuccess()
        }
    }

    HandleOneTimeEvent(
        state = state,
        condition = { it.resendSuccess },
        onEvent = { },
        onClear = { }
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
        onAction = { viewModel.onAction(it) }
    )
}

@Composable
private fun VerificationContent(
    state: VerificationState,
    onAction: (VerificationAction) -> Unit
) {
    val countdown = remember {
        CountDownTimerWrapper(
            onFinish = { }
        )
    }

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
                    isLoading = state.isLoading,
                    onResendClick = {
                        onAction(VerificationAction.ResendOtp)
                        countdown.reset()
                    }
                )
            }
        }
    }
}

@Composable
fun ResendButton(
    isResendingOtp: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    initialCountdownSeconds: Long = 60L,
    onResendClick: () -> Unit
) {
    var countdownState by remember { mutableLongStateOf(initialCountdownSeconds) }
    var isTimerActive by remember { mutableStateOf(true) }
    var timerWrapper by remember { mutableStateOf<CountDownTimerWrapper?>(null) }

    LaunchedEffect(Unit) {
        val wrapper = CountDownTimerWrapper(
            totalTimeMillis = initialCountdownSeconds * 1000,
            onFinish = {
                countdownState = 0L
                isTimerActive = false
            }
        )

        timerWrapper = wrapper

        wrapper.timer.collect { millisUntilFinished ->
            countdownState = millisUntilFinished / 1000
        }
    }

    LaunchedEffect(isResendingOtp) {
        if (!isResendingOtp && !isTimerActive) {
            timerWrapper?.reset()
            isTimerActive = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            timerWrapper?.cancel()
            timerWrapper = null
        }
    }

    MedicineAIOutlinedActionButton(
        text = if (countdownState > 0)
            stringResource(R.string.resend) + " (${countdownState}s)"
        else stringResource(R.string.resend),
        onClick = { onResendClick() },
        isLoading = isResendingOtp,
        enabled = countdownState == 0L && !isLoading,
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