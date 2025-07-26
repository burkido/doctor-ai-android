package com.burkido.home.presentation.mapper

import com.burkido.home.domain.ExploreTopicItem
import com.burkido.home.presentation.model.ExploreTopicItemUi
import com.burkido.presentation.ui.UiText
import com.burkido.presentation.ui.toIconUi
import com.medicineai.home.presentation.R

fun ExploreTopicItem.toUi(): ExploreTopicItemUi {
    return ExploreTopicItemUi(
        title = iconIdToTitle(iconId),
        topic = topic,
        description = iconIdToDescription(iconId),
        icon = iconId.toIconUi(),
    )
}

private fun iconIdToTitle(iconId: Int): UiText {
    return when (iconId) {
        2 -> UiText.StringResource(R.string.anatomy_title)
        3 -> UiText.StringResource(R.string.physiology_title)
        4 -> UiText.StringResource(R.string.biochemistry_title)
        5 -> UiText.StringResource(R.string.cell_biology_title)
        6 -> UiText.StringResource(R.string.pathology_title)
        7 -> UiText.StringResource(R.string.pharmacology_title)
        8 -> UiText.StringResource(R.string.immunology_title)
        9 -> UiText.StringResource(R.string.internal_medicine_title)
        10 -> UiText.StringResource(R.string.neurology_title)
        11 -> UiText.StringResource(R.string.gynecology_title)
        12 -> UiText.StringResource(R.string.pediatrics_title)
        13 -> UiText.StringResource(R.string.quiz_title)
        else -> UiText.StringResource(R.string.default_title)
    }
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