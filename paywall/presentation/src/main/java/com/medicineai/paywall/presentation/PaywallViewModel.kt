package com.medicineai.paywall.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adapty.Adapty
import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.ui.AdaptyUI
import com.adapty.utils.AdaptyResult
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.result.Result
import com.medicineai.core.analytics.Logger
import com.medicineai.paywall.data.logAdaptyPurchaseEvent
import com.medicineai.paywall.domain.PaywallRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val paywallRepository: PaywallRepository,
    private val secureAuthDatastoreProvider: SecureAuthDatastoreProvider,
    private val logger: Logger
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaywallState())
    val uiState: StateFlow<PaywallState> = _uiState.asStateFlow()

    fun loadPaywall(placementId: String) {
        Timber.d("[PAYWALL] Starting to load paywall with placementId: $placementId")
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                Timber.d("[PAYWALL] Calling getPaywall for placementId: $placementId")
                val paywall = fetchPaywall(placementId)
                if (paywall != null) {
                    Timber.d("[PAYWALL] Paywall loaded successfully: ${paywall.placement.id}, hasViewConfiguration: ${paywall.hasViewConfiguration}")

                    Timber.d("[PAYWALL] Loading paywall products...")
                    val products = fetchPaywallProducts(paywall)
                    Timber.d("[PAYWALL] Products loaded: ${products.size} products found")
                    products.forEachIndexed { index, product ->
                        Timber.d("[PAYWALL] Product $index: vendorProductId=${product.vendorProductId}, localizedTitle=${product.localizedTitle}")
                    }

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        paywall = paywall,
                        products = products,
                        hasViewConfiguration = paywall.hasViewConfiguration
                    )
                    Timber.d("[PAYWALL] UI State updated with paywall data")

                    if (paywall.hasViewConfiguration) {
                        Timber.d("[PAYWALL] Paywall has view configuration, loading it...")
                        loadViewConfiguration()
                    } else {
                        Timber.d("[PAYWALL] Paywall does not have view configuration")
                    }
                } else {
                    Timber.e("[PAYWALL] Failed to load paywall - paywall is null")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to load paywall"
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "[PAYWALL] Exception occurred while loading paywall")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }

    fun notifyServerForSuccessfulPurchase() {
        viewModelScope.launch {
            val userId = secureAuthDatastoreProvider.readValue().userId

            when (val result = paywallRepository.notifyUserSubscriptionStatus()) {
                is Result.Failure -> Timber.e("[PaywallViewModel] Failed to notify server for successful purchase: ${result.error}")
                is Result.Success -> {
                    Timber.d("[PaywallViewModel] Successfully notified server for successful purchase for userId: $userId")
                    _uiState.value = _uiState.value.copy(serverNotifiedSuccess = true)
                }
            }
        }
    }

    fun clearServerNotification() {
        _uiState.value = _uiState.value.copy(serverNotifiedSuccess = false)
    }

    fun logPurchaseSuccess(productId: String?, placementId: String?) {
        viewModelScope.launch {
            val customerUserId = getCustomerUserId()
            try {
                logger.logAdaptyPurchaseEvent(
                    customerUserId = customerUserId,
                    purchaseStatus = "purchased",
                    productId = productId,
                    placementId = placementId
                )
                Timber.d("[PaywallViewModel] Logged purchase success for productId: $productId, customerUserId: $customerUserId")
            } catch (e: Exception) {
                Timber.e(e, "[PaywallViewModel] Failed to log purchase success for productId: $productId, customerUserId: $customerUserId")
            }
        }
    }

    fun logPurchaseFailure(errorMessage: String, placementId: String) {
        viewModelScope.launch {
            val customerUserId = getCustomerUserId()
            try {
                logger.logAdaptyPurchaseEvent(
                    customerUserId = customerUserId,
                    purchaseStatus = "failed",
                    productId = null,
                    placementId = placementId,
                    errorMessage = errorMessage
                )
                Timber.d("[PaywallViewModel] Logged purchase failure for customerUserId: $customerUserId, error: $errorMessage")
            } catch (e: Exception) {
                Timber.e(e, "[PaywallViewModel] Failed to log purchase failure for customerUserId: $customerUserId, error: $errorMessage")
            }
        }
    }

    fun logPaywallClosed(placementId: String?) {
        viewModelScope.launch {
            try {
                val customerUserId = getCustomerUserId()
                logger.logAdaptyPurchaseEvent(
                    customerUserId = customerUserId,
                    purchaseStatus = "closed_without_purchase",
                    productId = null,
                    placementId = placementId
                )
                Timber.d("[PaywallViewModel] Logged paywall closed for customerUserId: $customerUserId")
            } catch (e: Exception) {
                Timber.e(e, "[PaywallViewModel] Failed to log paywall closed")
            }
        }
    }

    private suspend fun getCustomerUserId(): String? {
        return try {
            val profile = fetchAdaptyProfile()
            profile?.customerUserId
        } catch (e: Exception) {
            Timber.e(e, "[PaywallViewModel] Failed to get customer user ID")
            null
        }
    }

    private suspend fun fetchAdaptyProfile() = suspendCancellableCoroutine { continuation ->
        Adapty.getProfile { result ->
            when (result) {
                is AdaptyResult.Success -> continuation.resume(result.value)
                is AdaptyResult.Error -> {
                    Timber.e("[PAYWALL] Failed to get Adapty profile: ${result.error.message}")
                    continuation.resume(null)
                }
            }
        }
    }

    private fun loadViewConfiguration() {
        val paywall = _uiState.value.paywall ?: return
        Timber.d("[PAYWALL] Loading view configuration for paywall: ${paywall.placement.id}")

        viewModelScope.launch {
            try {
                val viewConfig = fetchViewConfiguration(paywall)
                if (viewConfig != null) {
                    Timber.d("[PAYWALL] View configuration loaded successfully")
                    _uiState.value = _uiState.value.copy(
                        viewConfiguration = viewConfig
                    )
                } else {
                    Timber.w("[PAYWALL] View configuration is null")
                    _uiState.value = _uiState.value.copy(
                        viewConfiguration = null
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "[PAYWALL] Exception occurred while loading view configuration")
                _uiState.value = _uiState.value.copy(
                    error = "Failed to load view configuration: ${e.message}"
                )
            }
        }
    }

    private suspend fun fetchPaywall(placementId: String): AdaptyPaywall? =
        suspendCancellableCoroutine { continuation ->
            Timber.d("[PAYWALL] Requesting paywall from Adapty SDK for placementId: $placementId")
            Adapty.getPaywall(placementId) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        Timber.d("[PAYWALL] Adapty.getPaywall SUCCESS - received paywall: ${result.value.placement.id}")
                        continuation.resume(result.value)
                    }

                    is AdaptyResult.Error -> {
                        Timber.e("[PAYWALL] Adapty.getPaywall ERROR - ${result.error.message}")
                        continuation.resume(null)
                    }
                }
            }
        }

    private suspend fun fetchPaywallProducts(paywall: AdaptyPaywall): List<AdaptyPaywallProduct> =
        suspendCancellableCoroutine { continuation ->
            Timber.d("[PAYWALL] Requesting paywall products from Adapty SDK for paywall: ${paywall.placement.id}")
            Adapty.getPaywallProducts(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        Timber.d("[PAYWALL] Adapty.getPaywallProducts SUCCESS - received ${result.value.size} products")
                        continuation.resume(result.value)
                    }

                    is AdaptyResult.Error -> {
                        Timber.e("[PAYWALL] Adapty.getPaywallProducts ERROR - message: ${result.error.message}, original error: ${result.error.originalError}, code: ${result.error.adaptyErrorCode}")
                        continuation.resume(emptyList())
                    }
                }
            }
        }

    private suspend fun fetchViewConfiguration(paywall: AdaptyPaywall): AdaptyUI.LocalizedViewConfiguration? =
        suspendCancellableCoroutine { continuation ->
            Timber.d("[PAYWALL] Requesting view configuration from AdaptyUI for paywall: ${paywall.placement.id}")
            AdaptyUI.getViewConfiguration(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        Timber.d("[PAYWALL] AdaptyUI.getViewConfiguration SUCCESS - view configuration received")
                        continuation.resume(result.value)
                    }

                    is AdaptyResult.Error -> {
                        Timber.e("[PAYWALL] AdaptyUI.getViewConfiguration ERROR - ${result.error.message}")
                        continuation.resume(null)
                    }
                }
            }
        }


}