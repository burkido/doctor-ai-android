package com.burkido.presentation.ui

import com.medicineai.core.presentation.ui.R
import com.medicineai.core.presentation.designsystem.R as DesignSystemR

fun Int.toIconUi(): Int =
    when (this) {
        0 -> DesignSystemR.drawable.medicine_ai_logo
        1 -> R.drawable.ic_round_person_24
        2 -> R.drawable.ic_anatomy_24
        3 -> R.drawable.ic_physiology_24
        4 -> R.drawable.ic_biochemistry_24
        5 -> R.drawable.ic_cell_biology_24
        6 -> R.drawable.ic_pathology_24
        7 -> R.drawable.ic__pharmacology_24
        8 -> R.drawable.ic_immunology_24
        9 -> R.drawable.ic_internal_medicine_24
        10 -> R.drawable.ic_neurology_24
        11 -> R.drawable.ic_gynecology_24
        12 -> R.drawable.ic_pediatrics_24
        13 -> R.drawable.ic_quiz_24
        else -> DesignSystemR.drawable.medicine_ai_logo
    }

fun Int.toIconId(): Int =
    when (this) {
        DesignSystemR.drawable.medicine_ai_logo -> 0
        R.drawable.ic_round_person_24 -> 1
        R.drawable.ic_anatomy_24 -> 2
        R.drawable.ic_physiology_24 -> 3
        R.drawable.ic_biochemistry_24 -> 4
        R.drawable.ic_cell_biology_24 -> 5
        R.drawable.ic_pathology_24 -> 6
        R.drawable.ic__pharmacology_24 -> 7
        R.drawable.ic_immunology_24 -> 8
        R.drawable.ic_internal_medicine_24 -> 9
        R.drawable.ic_neurology_24 -> 10
        R.drawable.ic_gynecology_24 -> 11
        R.drawable.ic_pediatrics_24 -> 12
        R.drawable.ic_quiz_24 -> 13
        else -> 0
    }