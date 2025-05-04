package com.burkido.core.datastore

import kotlinx.serialization.Serializable

@Serializable
data class AdList(
    val ads: Set<AdInfo> = emptySet()
)