package com.medicineai.paywall.domain

import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyPurchaseParameters
import com.adapty.ui.AdaptyUI
import com.adapty.utils.AdaptyResult

interface PaywallRepository {
    suspend fun getPaywall(placementId: String): AdaptyPaywall?
    suspend fun getPaywallProducts(paywall: AdaptyPaywall): List<AdaptyPaywallProduct>
    suspend fun getViewConfiguration(paywall: AdaptyPaywall): AdaptyUI.LocalizedViewConfiguration?
    suspend fun makePurchase(product: AdaptyPaywallProduct): AdaptyResult<Any>
    suspend fun makePurchaseWithUpdate(
        product: AdaptyPaywallProduct,
        updateParams: AdaptyPurchaseParameters
    ): AdaptyResult<Any>
    suspend fun restorePurchases(): AdaptyResult<Any>
}