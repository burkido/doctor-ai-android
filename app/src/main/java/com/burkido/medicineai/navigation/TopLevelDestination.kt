package com.burkido.medicineai.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.burkido.medicineai.R
import com.burkido.presentation.designsystem.theme.MedicineAIICons
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable data object ForYouRoute

enum class TopLevelDestination(
    @DrawableRes val selectedIcon: Int,
    @DrawableRes val unselectedIcon: Int,
    @StringRes val iconTextId: Int,
    @StringRes val titleTextId: Int,
    val route: KClass<*>
) {
    HOME(
        selectedIcon = MedicineAIICons.Bolt,
        unselectedIcon = MedicineAIICons.Bolt,
        iconTextId = R.string.app_name,
        titleTextId = R.string.app_name,
        route = ForYouRoute::class
    ),
    CHATS(
        selectedIcon = MedicineAIICons.Bolt,
        unselectedIcon = MedicineAIICons.Bolt,
        iconTextId = R.string.app_name,
        titleTextId = R.string.app_name,
        route = ForYouRoute::class
    ),
    PROFILE(
        selectedIcon = MedicineAIICons.Bolt,
        unselectedIcon = MedicineAIICons.Bolt,
        iconTextId = R.string.app_name,
        titleTextId = R.string.app_name,
        route = ForYouRoute::class
    )
}