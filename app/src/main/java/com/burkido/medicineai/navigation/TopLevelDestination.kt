package com.burkido.medicineai.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.burkido.home.presentation.navigation.HomeRoute
import com.burkido.inbox.presentation.navigation.InboxRoute
import com.burkido.medicineai.R
import kotlin.reflect.KClass

enum class TopLevelDestination(
    @DrawableRes val selectedIcon: Int,
    @DrawableRes val unselectedIcon: Int,
    @StringRes val iconTextId: Int,
    @StringRes val titleTextId: Int,
    val route: KClass<*>
) {
    HOME(
        selectedIcon = com.medicineai.core.presentation.designsystem.R.drawable.ic_outline_bolt_24,
        unselectedIcon = com.medicineai.home.presentation.R.drawable.ic_outline_bolt_24,
        iconTextId = R.string.app_name,
        titleTextId = R.string.home,
        route = HomeRoute::class
    ),
    INBOX(
        selectedIcon = R.drawable.ic_baseline_inbox_24,
        unselectedIcon = R.drawable.ic_outline_inbox_24,
        iconTextId = R.string.app_name,
        titleTextId = R.string.inbox,
        route = InboxRoute::class
    )
}