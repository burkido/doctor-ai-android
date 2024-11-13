package com.burkido.onboarding.presentation.components

import androidx.annotation.StringRes
import com.burkido.onboarding.presentation.model.ImageSource
import com.medicineai.onboarding.presentation.R

sealed class OnboardingPage(
    val image: ImageSource,
    @StringRes val title: Int,
    @StringRes val description: Int,
) {
    data object FirstScreen: OnboardingPage(
        image = ImageSource.Drawable(R.drawable.onboarding_first_img),
        title = R.string.onboarding_title_first,
        description = R.string.onboarding_desc_first
    )
    data object SecondScreen: OnboardingPage(
        image = ImageSource.Drawable(R.drawable.onboarding_second_img),
        title = R.string.onboarding_title_second,
        description = R.string.onboarding_desc_second
    )
    data object ThirdScreen: OnboardingPage(
        image = ImageSource.Drawable(R.drawable.onboarding_third_img),
        title = R.string.onboarding_title_third,
        description = R.string.onboarding_desc_third
    )
    data object FourthScreen: OnboardingPage(
        image = ImageSource.Raw(R.raw.secure_animation),
        title = R.string.onboarding_title_fourth,
        description = R.string.onboarding_desc_fourth
    )
}