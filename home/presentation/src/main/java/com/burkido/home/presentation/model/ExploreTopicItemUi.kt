package com.burkido.home.presentation.model

import androidx.annotation.DrawableRes

data class ExploreTopicItemUi(
    @DrawableRes val icon: Int,
    val title: String,
    val description: String,
    val namespace: String
)