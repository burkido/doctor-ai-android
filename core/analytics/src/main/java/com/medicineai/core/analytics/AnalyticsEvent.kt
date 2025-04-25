package com.medicineai.core.analytics

import com.google.firebase.analytics.FirebaseAnalytics

data class AnalyticsEvent(
    val type: String,
    val extras: List<Param> = emptyList(),
) {

    class Types {
        companion object {
            const val SCREEN_VIEW = FirebaseAnalytics.Event.SCREEN_VIEW
        }
    }

    data class Param(val key: String, val value: String)

    class ParamKeys {
        companion object {
            const val SCREEN_NAME = "screen_name"
        }
    }
}