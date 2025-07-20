package com.burkido.home.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class ExploreTopicItemUi(
    val title: String,
    val topic: String,
    @StringRes val description: Int,
    @DrawableRes val icon: Int
)