package com.medicineai.paywall.data

import com.medicineai.core.analytics.AnalyticsEvent
import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.AnalyticsEvent.Types
import com.medicineai.core.analytics.Logger

internal fun Logger.logAdaptyPurchaseEvent(
    customerUserId: String?,
    purchaseStatus: String,
    productId: String? = null,
    placementId: String? = null,
    errorMessage: String? = null,
) {
    logEvent(
        AnalyticsEvent(
            type = Types.ADAPTY_PURCHASE,
            extras = listOf(
                Param(key = "customer_user_id", value = customerUserId ?: "unknown"),
                Param(key = "purchase_status", value = purchaseStatus),
                Param(key = "product_id", value = productId ?: "unknown"),
                Param(key = "placement_id", value = placementId ?: "unknown"),
                Param(key = "timestamp", value = System.currentTimeMillis().toString()),
                Param(key = "error_message", value = errorMessage ?: "-"),
            ),
        ),
    )
}