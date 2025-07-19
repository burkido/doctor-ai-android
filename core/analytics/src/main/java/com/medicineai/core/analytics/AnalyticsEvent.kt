package com.medicineai.core.analytics

import com.google.firebase.analytics.FirebaseAnalytics

data class AnalyticsEvent(
    val type: String,
    val extras: List<Param> = emptyList(),
) {

    class Types {
        companion object {
            const val SCREEN_VIEW = FirebaseAnalytics.Event.SCREEN_VIEW
            const val LOGIN = FirebaseAnalytics.Event.LOGIN
            const val SIGN_UP = FirebaseAnalytics.Event.SIGN_UP

            const val REGISTER_ADAPTY: String = "register_adapty"
            const val ADAPTY_PURCHASE = "adapty_purchase"

            const val FORGOT_PASSWORD_CLICK = "forgot_password_click"
            const val SIGN_UP_CLICK = "sign_up_click"
            const val TOGGLE_PASSWORD_VISIBILITY = "toggle_password_visibility"
            const val LOGIN_FROM_REGISTER_CLICK = "login_from_register_click"
            const val PASSWORD_RESET_ATTEMPT = "password_reset_attempt"
            const val PASSWORD_RESET_SUCCESS = "password_reset_success" 
            const val PASSWORD_RESET_FAILURE = "password_reset_failure"
            const val VERIFICATION_ATTEMPT = "verification_attempt"
            const val VERIFICATION_SUCCESS = "verification_success"
            const val VERIFICATION_FAILURE = "verification_failure"
            const val RESEND_CODE_ATTEMPT = "resend_code_attempt"
            const val RESEND_CODE_SUCCESS = "resend_code_success"
            const val RESEND_CODE_FAILURE = "resend_code_failure"
            const val FORGOT_PASSWORD_ATTEMPT = "forgot_password_attempt"
            const val FORGOT_PASSWORD_SUCCESS = "forgot_password_success"
            const val FORGOT_PASSWORD_FAILURE = "forgot_password_failure"
            const val FORGOT_PASSWORD_BACK_CLICK = "forgot_password_back_click"
            
            // Chat screen events
            const val CHAT_SEND_MESSAGE = "chat_send_message"
            const val CHAT_DELETE_MESSAGE = "chat_delete_message"
            const val CHAT_JUMP_TO_BOTTOM = "chat_jump_to_bottom"
            const val CHAT_SELECT_MESSAGE = "chat_select_message"
            const val CHAT_DELETE_MESSAGES = "chat_delete_messages"
            const val CHAT_RENAME_CLICK = "chat_rename_click"
            const val CHAT_RENAME_SUBMIT = "chat_rename_submit"
            const val CHAT_DELETE_CLICK = "chat_delete_click"
            const val CHAT_NEW_CLICK = "chat_new_click"
            const val CHAT_CLICK_UPGRADE = "chat_click_upgrade"
        }
    }

    data class Param(val key: String, val value: String)

    class ParamKeys {
        companion object {
            const val USER_ID = "user_id"
            const val SCREEN_NAME = FirebaseAnalytics.Param.SCREEN_NAME
            const val METHOD = FirebaseAnalytics.Param.METHOD
            const val SUCCESS = FirebaseAnalytics.Param.SUCCESS

            const val ERROR_MESSAGE = "error_message"
            const val IS_VISIBLE = "is_visible"
            const val HAS_INVITE_CODE = "has_invite_code"
            
            // Chat parameter keys
            const val MESSAGE_ID = "message_id"
            const val MESSAGE_LENGTH = "message_length"
            const val SELECTION_COUNT = "selection_count"
            const val OLD_TITLE = "old_title"
            const val NEW_TITLE = "new_title"
            const val CHAT_ID = "chat_id"
            const val MESSAGE_TYPE = "message_type"
        }
    }
}