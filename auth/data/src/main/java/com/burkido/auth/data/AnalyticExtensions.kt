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