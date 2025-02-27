package com.burkido.home.domain

import kotlinx.serialization.Serializable

@Serializable
data class ExploreTopicItem(
    val title: String,
    val topic: String,
    val description: String
)