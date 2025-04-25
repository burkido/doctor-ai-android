package com.medicineai.core.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf


@Composable
fun TrackScreenViewEvent(
    screenName: String,
    analyticsHelper: Logger = LocalAnalyticsHelper.current,
) = DisposableEffect(Unit) {
    analyticsHelper.logScreenView(screenName)
    onDispose {}
}

val LocalAnalyticsHelper = staticCompositionLocalOf<Logger> {
    NoOpAnalyticsHelper()
}

class NoOpAnalyticsHelper : Logger {
    override fun logEvent(event: AnalyticsEvent) = Unit
}
