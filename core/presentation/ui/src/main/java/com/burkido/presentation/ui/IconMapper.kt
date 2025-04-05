package com.burkido.presentation.ui

import com.medicineai.core.presentation.ui.R
import com.medicineai.core.presentation.designsystem.R as DesignSystemR

fun Int.toIconUi(): Int =
    when (this) {
        0 -> DesignSystemR.drawable.medicine_ai_logo
        1 -> R.drawable.ic_baseline_person_24
        2 -> R.drawable.ic_infectious_diseases
        3 -> R.drawable.ic_autoimmune_chronic_diseases
        4 -> R.drawable.ic_public_health_and_preventive_medicine
        5 -> R.drawable.ic_mental_health_24
        6 -> R.drawable.ic_pulmonology_24
        7 -> R.drawable.ic_cardiovascular_24
        8 -> R.drawable.ic_anatomy_24
        else -> DesignSystemR.drawable.medicine_ai_logo
    }

fun Int.toIconId(): Int =
    when (this) {
        DesignSystemR.drawable.medicine_ai_logo -> 0
        R.drawable.ic_baseline_person_24 -> 1
        R.drawable.ic_infectious_diseases -> 2
        R.drawable.ic_autoimmune_chronic_diseases -> 3
        R.drawable.ic_public_health_and_preventive_medicine -> 4
        R.drawable.ic_mental_health_24 -> 5
        R.drawable.ic_pulmonology_24 -> 6
        R.drawable.ic_cardiovascular_24 -> 7
        R.drawable.ic_anatomy_24 -> 8
        else -> 0
    }