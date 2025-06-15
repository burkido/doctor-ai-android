package com.burkido.home.presentation.mapper

import com.burkido.home.domain.ExploreTopicItem
import com.burkido.home.presentation.model.ExploreTopicItemUi
import com.burkido.presentation.ui.toIconUi
import com.medicineai.home.presentation.R

fun ExploreTopicItem.toUi(): ExploreTopicItemUi {
    return ExploreTopicItemUi(
        title = title,
        topic = topic,
        description = iconIdToDescription(iconId),
        icon = iconId.toIconUi(),
    )
}

private fun iconIdToDescription(iconId: Int): Int {
    return when (iconId) {
        2 -> R.string.anatomy_description
        3 -> R.string.physiology_description
        4 -> R.string.biochemistry_description
        5 -> R.string.cell_biology_description
        6 -> R.string.pathology_description
        7 -> R.string.pharmacology_description
        8 -> R.string.immunology_description
        9 -> R.string.internal_medicine_description
        10 -> R.string.neurology_description
        11 -> R.string.gynecology_description
        12 -> R.string.pediatrics_description
        13 -> R.string.quiz_description
        else -> R.string.default_description
    }
}