package com.burkido.auth.presentation.extension

import com.medicineai.core.analytics.AnalyticsEvent
import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.Logger

// Login analytics events
internal fun Logger.logLoginAttempt() =
    logEvent(
        AnalyticsEvent(
            type = "login_attempt",
            extras = emptyList(),
        ),
    )

internal fun Logger.logLoginSuccess() =
    logEvent(
        AnalyticsEvent(
            type = "login_success",
            extras = emptyList(),
        ),
    )

internal fun Logger.logLoginFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = "login_failure",
            extras = listOf(
                Param(key = "error_message", value = errorMessage),
            ),
        ),
    )

internal fun Logger.logGoogleSignInAttempt() =
    logEvent(
        AnalyticsEvent(
            type = "google_sign_in_attempt",
            extras = emptyList(),
        ),
    )

internal fun Logger.logGoogleSignInSuccess() =
    logEvent(
        AnalyticsEvent(
            type = "google_sign_in_success",
            extras = emptyList(),
        ),
    )

internal fun Logger.logGoogleSignInFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = "google_sign_in_failure",
            extras = listOf(
                Param(key = "error_message", value = errorMessage),
            ),
        ),
    )

internal fun Logger.logForgotPasswordClick() =
    logEvent(
        AnalyticsEvent(
            type = "forgot_password_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logSignUpClick() =
    logEvent(
        AnalyticsEvent(
            type = "sign_up_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logTogglePasswordVisibility(isVisible: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "toggle_password_visibility",
            extras = listOf(
                Param(key = "is_visible", value = isVisible.toString()),
            ),
        ),
    )

// Register analytics events
internal fun Logger.logRegisterAttempt(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "register_attempt",
            extras = listOf(
                Param(key = "has_invite_code", value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logRegisterSuccess(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "register_success",
            extras = listOf(
                Param(key = "has_invite_code", value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logRegisterFailure(errorMessage: String, hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "register_failure",
            extras = listOf(
                Param(key = "error_message", value = errorMessage),
                Param(key = "has_invite_code", value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logGoogleRegisterAttempt(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "google_register_attempt",
            extras = listOf(
                Param(key = "has_invite_code", value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logGoogleRegisterSuccess(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "google_register_success",
            extras = listOf(
                Param(key = "has_invite_code", value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logGoogleRegisterFailure(errorMessage: String, hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = "google_register_failure",
            extras = listOf(
                Param(key = "error_message", value = errorMessage),
                Param(key = "has_invite_code", value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logLoginFromRegisterClick() =
    logEvent(
        AnalyticsEvent(
            type = "login_from_register_click",
            extras = emptyList(),
        ),
    )

// Set/Reset Password analytics events
internal fun Logger.logPasswordResetAttempt() =
    logEvent(
        AnalyticsEvent(
            type = "password_reset_attempt",
            extras = emptyList(),
        ),
    )

internal fun Logger.logPasswordResetSuccess() =
    logEvent(
        AnalyticsEvent(
            type = "password_reset_success",
            extras = emptyList(),
        ),
    )

internal fun Logger.logPasswordResetFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = "password_reset_failure",
            extras = listOf(
                Param(key = "error_message", value = errorMessage),
            ),
        ),
    )

// Verification analytics events
internal fun Logger.logVerificationAttempt() =
    logEvent(
        AnalyticsEvent(
            type = "verification_attempt",
            extras = emptyList(),
        ),
    )

internal fun Logger.logVerificationSuccess() =
    logEvent(
        AnalyticsEvent(
            type = "verification_success",
            extras = emptyList(),
        ),
    )

internal fun Logger.logVerificationFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = "verification_failure",
            extras = listOf(
                Param(key = "error_message", value = errorMessage),
            ),
        ),
    )

internal fun Logger.logResendCodeAttempt() =
    logEvent(
        AnalyticsEvent(
            type = "resend_code_attempt",
            extras = emptyList(),
        ),
    )

internal fun Logger.logResendCodeSuccess() =
    logEvent(
        AnalyticsEvent(
            type = "resend_code_success",
            extras = emptyList(),
        ),
    )

internal fun Logger.logResendCodeFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = "resend_code_failure",
            extras = listOf(
                Param(key = "error_message", value = errorMessage),
            ),
        ),
    )

// Forgot Password analytics events
internal fun Logger.logForgotPasswordAttempt() =
    logEvent(
        AnalyticsEvent(
            type = "forgot_password_attempt",
            extras = emptyList(),
        ),
    )

internal fun Logger.logForgotPasswordSuccess() =
    logEvent(
        AnalyticsEvent(
            type = "forgot_password_success",
            extras = emptyList(),
        ),
    )

internal fun Logger.logForgotPasswordFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = "forgot_password_failure",
            extras = listOf(
                Param(key = "error_message", value = errorMessage),
            ),
        ),
    )

internal fun Logger.logForgotPasswordBackClick() =
    logEvent(
        AnalyticsEvent(
            type = "forgot_password_back_click",
            extras = emptyList(),
        ),
    )