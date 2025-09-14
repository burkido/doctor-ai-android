package com.burkido.auth.presentation.register

sealed interface RegisterAction {
    data object StartInputCollect : RegisterAction
    data object OnLoginClick : RegisterAction
    data object OnGoogleClick : RegisterAction
    data object OnTogglePasswordVisibilityClick : RegisterAction
    data object OnToggleConfirmPasswordVisibilityClick : RegisterAction
    data object OnRegisterClick : RegisterAction
    data object OnConsumeUserMessageEvent : RegisterAction
    data object OnConsumeLoginNavigationEvent : RegisterAction
    data object OnConsumeVerificationNavigationEvent : RegisterAction
    data object OnConsumeHomeNavigationEvent : RegisterAction
}