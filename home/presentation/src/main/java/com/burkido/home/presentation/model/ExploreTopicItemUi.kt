package com.burkido.home.presentation.model

import androidx.annotation.DrawableRes

data class ExploreTopicItemUi(
    val title: String,
    val topic: String,
    val description: String,
    @DrawableRes val icon: Int
)