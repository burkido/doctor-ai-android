package com.burkido.home.data.model.response

import com.burkido.home.domain.ExploreTopicItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExploreTopicItemNetwork(
    val title: String,
    val topic: String,
    val description: String,
    @SerialName("icon_id")
    val iconId: Int
)

fun ExploreTopicItemNetwork.toDomain(): ExploreTopicItem {
    return ExploreTopicItem(
        title = title,
        topic = topic,
        description = description,
        iconId = iconId
    )
}