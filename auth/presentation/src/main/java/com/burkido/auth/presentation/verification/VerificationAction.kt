package com.burkido.auth.presentation.verification

sealed class VerificationAction {
    data class OtpTextChanged(val text: String) : VerificationAction()
    data object Verify : VerificationAction()
    data object ResendOtp : VerificationAction()
    data object OnCountdownFinish : VerificationAction()
    data object OnConsumeUserMessageEvent : VerificationAction()
}
