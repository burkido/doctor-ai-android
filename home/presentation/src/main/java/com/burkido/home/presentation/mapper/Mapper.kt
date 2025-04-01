package com.burkido.home.presentation.mapper

import com.burkido.home.domain.ExploreTopicItem
import com.burkido.home.presentation.model.ExploreTopicItemUi
import com.burkido.presentation.ui.toIconUi

fun ExploreTopicItem.toUi(): ExploreTopicItemUi {
    return ExploreTopicItemUi(
        title = title,
        topic = topic,
        description = description,
        icon = iconId.toIconUi(),
    )
}