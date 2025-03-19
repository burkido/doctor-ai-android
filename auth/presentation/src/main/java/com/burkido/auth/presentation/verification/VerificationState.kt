package com.burkido.auth.presentation.verification

import com.burkido.presentation.ui.UiText

data class VerificationState(
    val otpValue: String = "",
    val otpError: UiText = UiText.Empty,
    val isLoading: Boolean = false,
    val verificationSuccess: Boolean = false,
    val isResendingOtp: Boolean = false,
    val resendSuccess: Boolean = false,
    val userMessage: UiText = UiText.Empty
)