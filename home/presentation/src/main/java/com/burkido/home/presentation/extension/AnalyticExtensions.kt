package com.burkido.home.presentation.extension

import com.medicineai.core.analytics.AnalyticsEvent
import com.medicineai.core.analytics.AnalyticsEvent.Param
import com.medicineai.core.analytics.Logger
import com.burkido.home.presentation.model.ExploreTopicItemUi

internal fun Logger.logRemainingCreditsView(remainingCredits: Int) =
    logEvent(
        AnalyticsEvent(
            type = "remaining_credits_view",
            extras = listOf(
                Param(key = "remaining_credits", value = remainingCredits.toString()),
            ),
        ),
    )

internal fun Logger.logUpgradeClick(source: String = "remaining_credits_sheet") =
    logEvent(
        AnalyticsEvent(
            type = "upgrade_click",
            extras = listOf(
                Param(key = "source", value = source),
            ),
        ),
    )

internal fun Logger.logInviteFriendClick() =
    logEvent(
        AnalyticsEvent(
            type = "invite_friend_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logInviteFriendSend(email: String) =
    logEvent(
        AnalyticsEvent(
            type = "invite_friend_send",
            extras = listOf(
                Param(key = "email_domain", value = email.substringAfter('@', "unknown")),
            ),
        ),
    )

internal fun Logger.logProfileClick() =
    logEvent(
        AnalyticsEvent(
            type = "profile_view",
            extras = emptyList(),
        ),
    )

internal fun Logger.logConvertToNormalUserClick() =
    logEvent(
        AnalyticsEvent(
            type = "convert_to_normal_user_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logCopyUserId() =
    logEvent(
        AnalyticsEvent(
            type = "copy_user_id",
            extras = emptyList(),
        ),
    )

internal fun Logger.logRedeemCodeClick() =
    logEvent(
        AnalyticsEvent(
            type = "redeem_code_view",
            extras = emptyList(),
        ),
    )

internal fun Logger.logRedeemCodeSubmit(code: String) =
    logEvent(
        AnalyticsEvent(
            type = "redeem_code_submit",
            extras = listOf(
                Param(key = "code_length", value = code.length.toString()),
            ),
        ),
    )

internal fun Logger.logDeleteAccountClick() =
    logEvent(
        AnalyticsEvent(
            type = "delete_account_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logDeleteAccountConfirm() =
    logEvent(
        AnalyticsEvent(
            type = "delete_account_confirm",
            extras = emptyList(),
        ),
    )

internal fun Logger.logTopicClick(topic: ExploreTopicItemUi) =
    logEvent(
        AnalyticsEvent(
            type = "topic_click",
            extras = listOf(
                Param(key = "topic_name", value = topic.title),
                Param(key = "topic_category", value = topic.topic),
            ),
        ),
    )

internal fun Logger.logLanguageSettingClick(currentLanguage: String) =
    logEvent(
        AnalyticsEvent(
            type = "language_setting_click",
            extras = listOf(
                Param(key = "current_language", value = currentLanguage),
            ),
        ),
    )

internal fun Logger.logHelpClick() =
    logEvent(
        AnalyticsEvent(
            type = "help_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logPrivacyPolicyClick() =
    logEvent(
        AnalyticsEvent(
            type = "privacy_policy_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logTermsOfServiceClick() =
    logEvent(
        AnalyticsEvent(
            type = "terms_of_service_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logRateUsClick() =
    logEvent(
        AnalyticsEvent(
            type = "rate_us_click",
            extras = emptyList(),
        ),
    )

internal fun Logger.logSignOut() =
    logEvent(
        AnalyticsEvent(
            type = "sign_out",
            extras = emptyList(),
        ),
    )

internal fun Logger.logBottomSheetDisplayed(sheetName: String) =
    logEvent(
        AnalyticsEvent(
            type = "bottom_sheet_displayed",
            extras = listOf(
                Param(key = "sheet_name", value = sheetName),
            ),
        ),
    )

internal fun Logger.logFreeCreditView() =
    logEvent(
        AnalyticsEvent(
            type = "free_credit_view",
            extras = emptyList(),
        ),
    )

internal fun Logger.logSubscriptionView(type: String) =
    logEvent(
        AnalyticsEvent(
            type = "subscription_view",
            extras = listOf(
                Param(key = "subscription_type", value = type),
            ),
        ),
    )