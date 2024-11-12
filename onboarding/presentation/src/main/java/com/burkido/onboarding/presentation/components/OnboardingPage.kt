package com.burkido.onboarding.presentation.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.medicineai.onboarding.presentation.R

sealed class OnboardingPage(
    @DrawableRes val image: Int,
    @StringRes val title: Int,
    @StringRes val description: Int,
) {
    data object FirstScreen: OnboardingPage(
        image = R.drawable.onboarding_first_img,
        title = R.string.onboarding_title_first,
        description = R.string.onboarding_desc_first
    )
    data object SecondScreen: OnboardingPage(
        image = R.drawable.onboarding_first_img,
        title = R.string.onboarding_title_first,
        description = R.string.onboarding_desc_first
    )
    data object ThirdScreen: OnboardingPage(
        image = R.drawable.onboarding_first_img,
        title = R.string.onboarding_title_first,
        description = R.string.onboarding_desc_first
    )
}