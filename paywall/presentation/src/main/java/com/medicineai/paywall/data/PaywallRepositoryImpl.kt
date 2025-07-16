package com.medicineai.paywall.data

import com.adapty.Adapty
import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyPurchaseParameters
import com.adapty.ui.AdaptyUI
import com.adapty.utils.AdaptyResult
import com.medicineai.paywall.domain.PaywallRepository
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class PaywallRepositoryImpl @Inject constructor() : PaywallRepository {

    override suspend fun getPaywall(placementId: String): AdaptyPaywall? =
        suspendCancellableCoroutine { continuation ->
            Adapty.getPaywall(placementId) { result ->
                when (result) {
                    is AdaptyResult.Success -> continuation.resume(result.value)
                    is AdaptyResult.Error -> continuation.resume(null)
                }
            }
        }

    override suspend fun getPaywallProducts(paywall: AdaptyPaywall): List<AdaptyPaywallProduct> =
        suspendCancellableCoroutine { continuation ->
            Adapty.getPaywallProducts(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> continuation.resume(result.value)
                    is AdaptyResult.Error -> continuation.resume(emptyList())
                }
            }
        }

    override suspend fun getViewConfiguration(paywall: AdaptyPaywall): AdaptyUI.LocalizedViewConfiguration? =
        suspendCancellableCoroutine { continuation ->
            AdaptyUI.getViewConfiguration(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> continuation.resume(result.value)
                    is AdaptyResult.Error -> continuation.resume(null)
                }
            }
        }

    override suspend fun makePurchase(product: AdaptyPaywallProduct): AdaptyResult<Any> {
        throw NotImplementedError("makePurchase(product) requires Activity context and cannot be implemented here.")
    }

    override suspend fun makePurchaseWithUpdate(
        product: AdaptyPaywallProduct,
        updateParams: AdaptyPurchaseParameters
    ): AdaptyResult<Any> {
        throw NotImplementedError("makePurchaseWithUpdate requires Activity context and cannot be implemented here.")
    }

    override suspend fun restorePurchases(): AdaptyResult<Any> =
        suspendCancellableCoroutine { continuation ->
            Adapty.restorePurchases { result ->
                continuation.resume(result)
            }
        }
}