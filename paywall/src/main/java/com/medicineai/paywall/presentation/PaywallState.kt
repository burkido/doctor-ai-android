package com.medicineai.paywall.presentation

import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.ui.AdaptyUI

data class PaywallState(
    val isLoading: Boolean = false,
    val isPurchasing: Boolean = false,
    val isRestoring: Boolean = false,
    val error: String? = null,
    val paywall: AdaptyPaywall? = null,
    val products: List<AdaptyPaywallProduct> = emptyList(),
    val hasViewConfiguration: Boolean = false,
    val viewConfiguration: AdaptyUI.LocalizedViewConfiguration? = null,
    val purchaseResult: String? = null,
    val restoreResult: String? = null,
    val serverNotifiedSuccess: Boolean = false,
)