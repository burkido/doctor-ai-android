package com.medicineai.ad.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdResponse(
    @SerialName("ad_unit_id")
    val adUnitId: String,
)
