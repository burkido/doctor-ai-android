package com.burkido.auth.presentation.setpassword

sealed interface SetPasswordAction {
    data object StartInputCollect : SetPasswordAction
    data object OnTogglePasswordVisibilityClick : SetPasswordAction
    data object OnToggleConfirmPasswordVisibilityClick : SetPasswordAction
    data object OnSetPasswordClick : SetPasswordAction
    data object OnConsumeUserSuccessMessageEvent : SetPasswordAction
    data object OnConsumeUserErrorMessageEvent : SetPasswordAction
    data object OnConsumeLoginNavigationEvent : SetPasswordAction
}