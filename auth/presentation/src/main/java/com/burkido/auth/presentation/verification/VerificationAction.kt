package com.burkido.auth.presentation.verification

sealed class VerificationAction {
    data class OtpTextChanged(val text: String) : VerificationAction()
    data object Verify : VerificationAction()
    data object Resend : VerificationAction()
    data object OnConsumeUserMessageEvent : VerificationAction()
    data object OnConsumeSuccessVerification : VerificationAction()
    data object OnConsumeSuccessResendCode : VerificationAction()
}
