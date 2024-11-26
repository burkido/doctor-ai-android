package com.burkido.auth.presentation.register

sealed interface RegisterAction {
    data object OnLoginClick : RegisterAction
    data object OnTogglePasswordVisibilityClick : RegisterAction
    data object OnToggleConfirmPasswordVisibilityClick : RegisterAction
    data object OnRegisterClick : RegisterAction
    data object OnConsumeLoginNavigationEvent : RegisterAction
    data object OnConsumeRegistrationEvent : RegisterAction
}