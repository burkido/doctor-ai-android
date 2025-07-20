package com.medicineai.ad.remote

import kotlinx.serialization.Serializable

@Serializable
data class AdRequest(val adName: String)