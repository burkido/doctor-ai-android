package com.burkido.chats.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.burkido.presentation.designsystem.theme.MedicineAIICons
import com.medicineai.chats.presentation.R

enum class TabItem(
    @StringRes val title: Int,
    @DrawableRes val unselectedIcon: Int,
    @DrawableRes val selectedIcon: Int
) {
    ALL(
        title = R.string.all,
        unselectedIcon = MedicineAIICons.Bolt,
        selectedIcon = MedicineAIICons.Bolt
    ),
    FAVORITES(
        title = R.string.favorites,
        unselectedIcon = MedicineAIICons.Bolt,
        selectedIcon = MedicineAIICons.Bolt
    )
}