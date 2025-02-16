package com.burkido.medicineai.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.burkido.inbox.presentation.navigation.InboxRoute
import com.burkido.home.presentation.navigation.HomeRoute
import com.burkido.medicineai.R
import com.burkido.presentation.designsystem.theme.MedicineAIICons
import kotlin.reflect.KClass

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
        titleTextId = R.string.home,
        route = HomeRoute::class
    ),
    INBOX(
        selectedIcon = MedicineAIICons.Bolt,
        unselectedIcon = MedicineAIICons.Bolt,
        iconTextId = R.string.app_name,
        titleTextId = R.string.inbox,
        route = InboxRoute::class
    )
}