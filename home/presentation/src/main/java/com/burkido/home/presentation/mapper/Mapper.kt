package com.burkido.home.presentation.mapper

import com.burkido.home.domain.ExploreTopicItem
import com.burkido.home.presentation.model.ExploreTopicItemUi
import com.medicineai.core.presentation.designsystem.R as DesignSystemR

fun ExploreTopicItem.toUi(): ExploreTopicItemUi {
    val icon = when (title.lowercase()) {
        "technology" -> DesignSystemR.drawable.ic_outline_bolt_24
        "science" -> DesignSystemR.drawable.ic_outline_bolt_24
        "health" -> DesignSystemR.drawable.ic_outline_bolt_24
        "sports" -> DesignSystemR.drawable.ic_outline_bolt_24
        "business" -> DesignSystemR.drawable.ic_outline_bolt_24
        "entertainment" -> DesignSystemR.drawable.ic_outline_bolt_24
        "music" -> DesignSystemR.drawable.ic_outline_bolt_24
        "food" -> DesignSystemR.drawable.ic_outline_bolt_24
        "travel" -> DesignSystemR.drawable.ic_outline_bolt_24
        "education" -> DesignSystemR.drawable.ic_outline_bolt_24
        "art" -> DesignSystemR.drawable.ic_outline_bolt_24
        "politics" -> DesignSystemR.drawable.ic_outline_bolt_24
        "environment" -> DesignSystemR.drawable.ic_outline_bolt_24
        "fashion" -> DesignSystemR.drawable.ic_outline_bolt_24
        "gaming" -> DesignSystemR.drawable.ic_outline_bolt_24
        else -> DesignSystemR.drawable.ic_outline_bolt_24
    }

    return ExploreTopicItemUi(
        icon = icon,
        title = title,
        description = description,
        namespace = namespace
    )
}