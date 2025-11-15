package com.burkido.home.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.burkido.presentation.ui.UiText

data class ExploreTopicItemUi(
    val title: UiText,
    val topic: String,
    @StringRes val description: Int,
    @DrawableRes val icon: Int
)