package com.medicineai.core.analytics

interface Logger {
    fun logEvent(event: AnalyticsEvent)
}