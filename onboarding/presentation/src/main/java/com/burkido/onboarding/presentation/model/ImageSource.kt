package com.burkido.onboarding.presentation.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

sealed class ImageSource {
    data class Drawable(@DrawableRes val resId: Int) : ImageSource()
    data class Raw(@RawRes val resId: Int) : ImageSource()
}