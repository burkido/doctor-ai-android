package com.burkido.auth.data

import com.medicineai.core.analytics.AnalyticsEvent
import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.AnalyticsEvent.ParamKeys
import com.medicineai.core.analytics.AnalyticsEvent.Types
import com.medicineai.core.analytics.Logger

internal fun Logger.logAdaptyRegisterFailure(userId: String, errorMessage: String) =
    logEvent(
        AnalyticsEvent(
            type = Types.REGISTER_ADAPTY,
            extras = listOf(
                Param(key = ParamKeys.USER_ID, value = userId),
                Param(key = ParamKeys.SUCCESS, value = "0"),
                Param(key = ParamKeys.ERROR_MESSAGE, value = errorMessage),
            ),
        ),
    )

// Google-related logging extensions
fun Logger.logGoogleSignInAttempt() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
            ),
        ),
    )

fun Logger.logGoogleSignInSuccess() =
    logEvent(
        AnalyticsEvent(
            type = Types.LOGIN,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
                Param(key = ParamKeys.SUCCESS, value = "1"),
            ),
        ),
    )

fun Logger.logGoogleSignInFailure(errorMessage: String) =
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

fun Logger.logGoogleRegisterAttempt(hasInviteCode: Boolean) =
    logEvent(
        AnalyticsEvent(
            type = Types.SIGN_UP,
            extras = listOf(
                Param(key = ParamKeys.METHOD, value = "google"),
                Param(key = ParamKeys.HAS_INVITE_CODE, value = hasInviteCode.toString()),
            ),
        ),
    )

fun Logger.logGoogleRegisterSuccess(hasInviteCode: Boolean) =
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

fun Logger.logGoogleRegisterFailure(errorMessage: String, hasInviteCode: Boolean) =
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