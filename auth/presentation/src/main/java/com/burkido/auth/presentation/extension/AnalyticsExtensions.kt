package com.burkido.auth.presentation.extension

import com.medicineai.core.analytics.AnalyticsEvent
import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.AnalyticsEvent.Types
import com.medicineai.core.analytics.AnalyticsEvent.ParamKeys
import com.medicineai.core.analytics.Logger

// Login analytics events
internal fun Logger.logLoginAttempt() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "email"),
            ),
        ),
    )

internal fun Logger.logLoginSuccess() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "email"),
                Param(key = ParamKeys.SUCCESS, value = "1"),
            ),
        ),
    )

internal fun Logger.logLoginFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "email"),
                Param(key = ParamKeys.SUCCESS, value = "0"),
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
            ),
        ),
    )

internal fun Logger.logGoogleSignInAttempt() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
            ),
        ),
    )

internal fun Logger.logGoogleSignInSuccess() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
                Param(key = ParamKeys.SUCCESS, value = "1"),
            ),
        ),
    )

internal fun Logger.logGoogleSignInFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
                Param(key = ParamKeys.SUCCESS, value = "0"),
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
            ),
        ),
    )

internal fun Logger.logAnonymousSignInAttempt() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "anonymous"),
            ),
        ),
    )

internal fun Logger.logAnonymousSignInSuccess() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "anonymous"),
                Param(key = ParamKeys.SUCCESS, value = "1"),
            ),
        ),
    )

internal fun Logger.logAnonymousSignInFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "anonymous"),
                Param(key = ParamKeys.SUCCESS, value = "0"),
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
            ),
        ),
    )

internal fun Logger.logForgotPasswordClick() =
    logEvent(
        AnalyticsEvent(
            type = Types.FORGOT_PASSWORD_CLICK,
            extras = emptyList(),
        ),
    )

internal fun Logger.logSignUpClick() =
    logEvent(
        AnalyticsEvent(
            type = Types.SIGN_UP_CLICK,
            extras = emptyList(),
        ),
    )

internal fun Logger.logTogglePasswordVisibility(isVisible: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = Types.TOGGLE_PASSWORD_VISIBILITY,
            extras = listOf(
                Param(key = ParamKeys.IS_VISIBLE, value = isVisible.toString()),
            ),
        ),
    )

// Register analytics events
internal fun Logger.logRegisterAttempt(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = Types.SIGN_UP,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "email"),
                Param(key = ParamKeys.HAS_INVITE_CODE, value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logRegisterSuccess(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = Types.SIGN_UP,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "email"),
                Param(key = ParamKeys.SUCCESS, value = "1"),
                Param(key = ParamKeys.HAS_INVITE_CODE, value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logRegisterFailure(errorMessage: String, hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = Types.SIGN_UP,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "email"),
                Param(key = ParamKeys.SUCCESS, value = "0"),
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
                Param(key = ParamKeys.HAS_INVITE_CODE, value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logGoogleRegisterAttempt(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = Types.SIGN_UP,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
                Param(key = ParamKeys.HAS_INVITE_CODE, value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logGoogleRegisterSuccess(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = Types.SIGN_UP,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
                Param(key = ParamKeys.SUCCESS, value = "1"),
                Param(key = ParamKeys.HAS_INVITE_CODE, value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logGoogleRegisterFailure(errorMessage: String, hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = Types.SIGN_UP,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
                Param(key = ParamKeys.SUCCESS, value = "0"),
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
                Param(key = ParamKeys.HAS_INVITE_CODE, value = hasInviteCode.toString()),
            ),
        ),
    )

internal fun Logger.logLoginFromRegisterClick() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN_FROM_REGISTER_CLICK,
            extras = emptyList(),
        ),
    )

// Set/Reset Password analytics events
internal fun Logger.logPasswordResetAttempt() =
    logEvent(
        AnalyticsEvent(
            type = Types.PASSWORD_RESET_ATTEMPT,
            extras = emptyList(),
        ),
    )

internal fun Logger.logPasswordResetSuccess() =
    logEvent(
        AnalyticsEvent(
            type = Types.PASSWORD_RESET_SUCCESS,
            extras = emptyList(),
        ),
    )

internal fun Logger.logPasswordResetFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.PASSWORD_RESET_FAILURE,
            extras = listOf(
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
            ),
        ),
    )

// Verification analytics events
internal fun Logger.logVerificationAttempt() =
    logEvent(
        AnalyticsEvent(
            type = Types.VERIFICATION_ATTEMPT,
            extras = emptyList(),
        ),
    )

internal fun Logger.logVerificationSuccess() =
    logEvent(
        AnalyticsEvent(
            type = Types.VERIFICATION_SUCCESS,
            extras = emptyList(),
        ),
    )

internal fun Logger.logVerificationFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.VERIFICATION_FAILURE,
            extras = listOf(
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
            ),
        ),
    )

internal fun Logger.logResendCodeAttempt() =
    logEvent(
        AnalyticsEvent(
            type = Types.RESEND_CODE_ATTEMPT,
            extras = emptyList(),
        ),
    )

internal fun Logger.logResendCodeSuccess() =
    logEvent(
        AnalyticsEvent(
            type = Types.RESEND_CODE_SUCCESS,
            extras = emptyList(),
        ),
    )

internal fun Logger.logResendCodeFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.RESEND_CODE_FAILURE,
            extras = listOf(
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
            ),
        ),
    )

// Forgot Password analytics events
internal fun Logger.logForgotPasswordAttempt() =
    logEvent(
        AnalyticsEvent(
            type = Types.FORGOT_PASSWORD_ATTEMPT,
            extras = emptyList(),
        ),
    )

internal fun Logger.logForgotPasswordSuccess() =
    logEvent(
        AnalyticsEvent(
            type = Types.FORGOT_PASSWORD_SUCCESS,
            extras = emptyList(),
        ),
    )

internal fun Logger.logForgotPasswordFailure(errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.FORGOT_PASSWORD_FAILURE,
            extras = listOf(
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
            ),
        ),
    )

internal fun Logger.logForgotPasswordBackClick() =
    logEvent(
        AnalyticsEvent(
            type = Types.FORGOT_PASSWORD_BACK_CLICK,
            extras = emptyList(),
        ),
    )