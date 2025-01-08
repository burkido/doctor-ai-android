package com.burkido.home.presentation.model

import androidx.compose.ui.graphics.vector.ImageVector

data class ExploreTopicItem(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val namespace: String
)