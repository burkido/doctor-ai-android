package com.medicineai.paywall.data

import com.adapty.Adapty
import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyPurchaseParameters
import com.adapty.ui.AdaptyUI
import com.adapty.utils.AdaptyResult
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.EmptyDataResult
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.asEmptyDataResult
import com.burkido.core.network.post
import com.medicineai.paywall.domain.PaywallRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class PaywallRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient,
    private val secureAuthDatastoreProvider: SecureAuthDatastoreProvider
) : PaywallRepository {

    override suspend fun fetchPaywall(placementId: String): AdaptyPaywall? =
        suspendCancellableCoroutine { continuation ->
            Adapty.getPaywall(placementId) { result ->
                when (result) {
                    is AdaptyResult.Success -> continuation.resume(result.value)
                    is AdaptyResult.Error -> continuation.resume(null)
                }
            }
        }

    override suspend fun fetchPaywallProducts(paywall: AdaptyPaywall): List<AdaptyPaywallProduct> =
        suspendCancellableCoroutine { continuation ->
            Adapty.getPaywallProducts(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> continuation.resume(result.value)
                    is AdaptyResult.Error -> continuation.resume(emptyList())
                }
            }
        }

    override suspend fun fetchViewConfiguration(paywall: AdaptyPaywall): AdaptyUI.LocalizedViewConfiguration? =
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

    override suspend fun notifyUserSubscriptionStatus(): EmptyDataResult<DataError.Network> {
        val response = httpClient
            .post<Unit, UserSubscriptionStatusNetwork>("users/check-subscription", Unit)

        if (response is Result.Success) {
            secureAuthDatastoreProvider.setIsPremium(response.data.isPremium)
        }

        return response.asEmptyDataResult()
    }
}