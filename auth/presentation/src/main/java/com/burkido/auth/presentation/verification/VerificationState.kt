package com.burkido.auth.presentation.verification

import com.burkido.presentation.ui.UiText

data class VerificationState(
    val verificationCodeValue: String = "",
    val verificationCodeError: UiText = UiText.Empty,
    val isLoading: Boolean = false,
    val verificationSuccess: Boolean = false,
    val isResendingOtp: Boolean = false,
    val resendSuccess: Boolean = false,
    val userMessage: UiText = UiText.Empty
)