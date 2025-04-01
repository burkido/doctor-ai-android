package com.burkido.inbox.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.burkido.presentation.designsystem.theme.MedicineAIICons
import com.medicineai.inbox.presentation.R

enum class TabItem(
    @StringRes val title: Int,
    @DrawableRes val unselectedIcon: Int,
    @DrawableRes val selectedIcon: Int
) {
    ALL(
        title = R.string.all,
        unselectedIcon = R.drawable.ic_all_inbox_24,
        selectedIcon = R.drawable.ic_all_inbox_24
    ),
    FAVORITES(
        title = R.string.favorites,
        unselectedIcon = R.drawable.ic_baseline_bookmark_24,
        selectedIcon = R.drawable.ic_baseline_bookmark_24
    )
}