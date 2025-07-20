package com.medicineai.paywall.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserSubscriptionStatusNetwork(
    @SerialName("is_premium")
    val isPremium: Boolean
)
