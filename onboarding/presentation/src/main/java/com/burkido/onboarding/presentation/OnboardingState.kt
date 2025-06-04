package com.burkido.onboarding.presentation

data class OnboardingState(
    val screenToNavigate: String = "",
    val isCompleted: Boolean = false,
)