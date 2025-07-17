package com.medicineai.paywall.domain

import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyPurchaseParameters
import com.adapty.ui.AdaptyUI
import com.adapty.utils.AdaptyResult
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult

interface PaywallRepository {
    suspend fun fetchPaywall(placementId: String): AdaptyPaywall?
    suspend fun fetchPaywallProducts(paywall: AdaptyPaywall): List<AdaptyPaywallProduct>
    suspend fun fetchViewConfiguration(paywall: AdaptyPaywall): AdaptyUI.LocalizedViewConfiguration?
    suspend fun makePurchase(product: AdaptyPaywallProduct): AdaptyResult<Any>
    suspend fun makePurchaseWithUpdate(
        product: AdaptyPaywallProduct,
        updateParams: AdaptyPurchaseParameters
    ): AdaptyResult<Any>
    suspend fun restorePurchases(): AdaptyResult<Any>
    suspend fun notifyUserSubscriptionStatus() : EmptyDataResult<DataError.Network>
}