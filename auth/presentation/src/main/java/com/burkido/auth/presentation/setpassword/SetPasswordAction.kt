package com.burkido.auth.presentation.setpassword

sealed interface SetPasswordAction {
    data object OnTogglePasswordVisibilityClick : SetPasswordAction
    data object OnSetPasswordClick : SetPasswordAction
    data object OnConsumeLoginNavigationEvent : SetPasswordAction
}