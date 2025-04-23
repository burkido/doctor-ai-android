package com.medicineai.help.presentation

sealed interface HelpAction {
    data object StartInputCollect : HelpAction
    data object OnSendFeedback : HelpAction
    data object SuccessDialogConsumed : HelpAction
    //data object OnBackClick : HelpAction
}