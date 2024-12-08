package com.burkido.auth.presentation.forgotpassword

sealed interface ForgotPasswordAction {
    data object StartInputCollect : ForgotPasswordAction
    data object OnBackClick : ForgotPasswordAction
    data object OnSendClick : ForgotPasswordAction
    data object OnConsumeBackClick : ForgotPasswordAction
}