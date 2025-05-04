package com.burkido.core.datastore

import kotlinx.serialization.Serializable

@Serializable
data class AdInfo(
    val adUnitId: String,
    val name: String,
    val lastUpdated: Long,
)