package com.medicineai.core.analytics

import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.AnalyticsEvent.ParamKeys
import com.medicineai.core.analytics.AnalyticsEvent.Types

fun Logger.logScreenView(screenName: String) {
    logEvent(
        AnalyticsEvent(
            type = Types.SCREEN_VIEW,
            extras = listOf(Param(ParamKeys.SCREEN_NAME, screenName))
        )
    )
}