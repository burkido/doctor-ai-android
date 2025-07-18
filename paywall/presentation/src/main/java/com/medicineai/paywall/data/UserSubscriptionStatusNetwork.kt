package com.medicineai.paywall.data

import kotlinx.serialization.SerialName

data class UserSubscriptionStatusNetwork(
    @SerialName("is_premium")
    val isPremium: Boolean
)
