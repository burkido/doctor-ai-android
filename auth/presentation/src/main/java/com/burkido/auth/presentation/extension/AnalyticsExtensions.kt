package com.burkido.auth.presentation.extension

import com.medicineai.core.analytics.AnalyticsEvent
import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.Logger

internal fun Logger.logLoginAttempt(emailDomain: String) =
    logEvent(
        AnalyticsEvent(
            type = "login_attempt",
            extras = listOf(
                Param(key = "email_domain", value = emailDomain.substringAfter('@', "unknown")),
            ),
        ),
    )

internal fun Logger.logLoginSuccess(emailDomain: String) =
    logEvent(
        AnalyticsEvent(
            type = "login_success",
            extras = listOf(
                Param(key = "email_domain", value = emailDomain.substringAfter('@', "unknown")),
            ),
        ),
    )

internal fun Logger.logLoginFailure(emailDomain: String, errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = "login_failure",
            extras = listOf(
                Param(key = "email_domain", value = emailDomain.substringAfter('@', "unknown")),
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

internal fun Logger.logGoogleSignInSuccess(emailDomain: String) =
    logEvent(
        AnalyticsEvent(
            type = "google_sign_in_success",
            extras = listOf(
                Param(key = "email_domain", value = emailDomain.substringAfter('@', "unknown")),
            ),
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