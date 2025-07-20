package com.burkido.auth.presentation.login

sealed interface LoginAction {
    data object StartInputCollect : LoginAction
    data object OnLoginClick : LoginAction
    data object OnGoogleClick : LoginAction
    data object OnAnonymousClick : LoginAction
    data object OnSignUpClick : LoginAction
    data object OnForgotPasswordClick: LoginAction
    data object OnTogglePasswordVisibilityClick : LoginAction
    data object OnConsumeUserMessageEvent: LoginAction
    data object OnConsumeForgotPasswordNavigationEvent : LoginAction
    data object OnConsumeSignUpNavigationEvent : LoginAction
    data object OnConsumeSuccessfulLoginNavigationEvent : LoginAction
}