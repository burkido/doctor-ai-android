package com.burkido.onboarding.presentation

sealed interface OnboardingAction {
    data object OnOnboardingCompleted : OnboardingAction
}