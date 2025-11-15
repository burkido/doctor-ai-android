package com.burkido.home.presentation.components

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.startActivity
import com.burkido.home.presentation.components.icons.CopyIcon
import com.burkido.home.presentation.components.icons.HelpIcon
import com.burkido.home.presentation.components.icons.LanguageIcon
import com.burkido.home.presentation.components.icons.PersonIcon
import com.burkido.home.presentation.components.icons.PrivacyPolicyIcon
import com.burkido.home.presentation.components.icons.RateIcon
import com.burkido.home.presentation.components.icons.RedeemIcon
import com.burkido.home.presentation.components.icons.TermsOfServiceIcon
import com.burkido.home.presentation.extension.logBottomSheetDisplayed
import com.burkido.home.presentation.extension.logCopyUserId
import com.burkido.home.presentation.extension.logDeleteAccountConfirm
import com.burkido.home.presentation.extension.logProfileClick
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.core.analytics.LocalAnalyticsHelper
import com.medicineai.home.presentation.R
import java.util.Locale

@Composable
fun ProfileBottomSheet(
    id: String,
    isExpanded: Boolean,
    isPremium: Boolean,
    isAnonymous: Boolean,
    creditCount: Short,
    isRedeemCodeLoading: Boolean = false,
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit,
    onEnterRedeemCodeClick: (String) -> Unit,
    onHelpClick: () -> Unit,
    onRateUsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onTermsOfServiceClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onConvertToNormalUserClick: () -> Unit
) {
    val logger = LocalAnalyticsHelper.current
    val clipboardManager = LocalClipboardManager.current

    // Redeem Code State
    var isRedeemCodeExpanded by remember { mutableStateOf(false) }
    val redeemCodeState = remember { TextFieldState() }

    // Free Membership State
    var isFreeMembershipExpanded by remember { mutableStateOf(false) }

    // DeleteAccount confirm state
    var showDeleteAccountConfirmation by remember { mutableStateOf(false) }

    // SignOut confirm state
    var showSignOutConfirmation by remember { mutableStateOf(false) }

    if (isExpanded) {
        logger.logBottomSheetDisplayed("profile_sheet")
        logger.logProfileClick()

        MedicineAIBottomModalSheet(
            skipPartiallyExpanded = true,
            onDismissRequest = onDismiss
        ) {
            ProfileContent(
                id = id,
                isPremium = isPremium,
                isAnonymous = isAnonymous,
                creditCount = creditCount,
                onFreeCreditClick = {
                    isFreeMembershipExpanded = true
                },
                onRedeemCodeClick = {
                    isRedeemCodeExpanded = true
                },
                onCopyUserId = {
                    clipboardManager.setText(AnnotatedString(id))
                    logger.logCopyUserId()
                },
                onHelpClick = onHelpClick,
                onRateUsClick = onRateUsClick,
                onPrivacyPolicyClick = onPrivacyPolicyClick,
                onTermsOfServiceClick = onTermsOfServiceClick,
                onDeleteAccountClick = {
                    showDeleteAccountConfirmation = true
                },
                onSignOutClick = {
                    if (isAnonymous) {
                        showSignOutConfirmation = true
                    } else {
                        onSignOutClick()
                    }
                },
                onConvertToNormalUserClick = onConvertToNormalUserClick
            )
        }
    }

    RedeemCodeBottomSheet(
        isExpanded = isRedeemCodeExpanded,
        codeState = redeemCodeState,
        isLoading = isRedeemCodeLoading,
        onDismiss = { isRedeemCodeExpanded = false },
        onRedeemClick = {
            onEnterRedeemCodeClick(redeemCodeState.text.toString())
            isRedeemCodeExpanded = false
        }
    )

    FreeMembershipBottomSheet(
        isExpanded = isFreeMembershipExpanded,
        onDismiss = { isFreeMembershipExpanded = false },
        onUpgradeClick = onUpgradeClick
    )

    DeleteAccountConfirmDialog(
        display = showDeleteAccountConfirmation,
        onDismiss = { showDeleteAccountConfirmation = false },
        onConfirm = {
            logger.logDeleteAccountConfirm()
            showDeleteAccountConfirmation = false
            onDeleteAccountClick()
        }
    )

    SignOutConfirmDialog(
        display = showSignOutConfirmation,
        onDismiss = { showSignOutConfirmation = false },
        onConfirm = {
            showSignOutConfirmation = false
            onSignOutClick()
        }
    )
}

@Composable
private fun ProfileContent(
    id: String,
    isPremium: Boolean,
    isAnonymous: Boolean,
    creditCount: Short,
    onFreeCreditClick: () -> Unit,
    onRedeemCodeClick: () -> Unit,
    onCopyUserId: () -> Unit,
    onHelpClick: () -> Unit,
    onRateUsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onTermsOfServiceClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onConvertToNormalUserClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacing.medium)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProfileHeader()
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
        AccountStatusSection(
            isPremium = isPremium,
            creditCount = creditCount,
            onFreeCreditClick = onFreeCreditClick
        )
        ProfileIcon()
        Column(modifier = Modifier.fillMaxWidth()) {
            LanguageSection()
            AccountSection(
                isAnonymous = isAnonymous,
                onConvertToNormalUserClick = onConvertToNormalUserClick
            )
            SettingsSection(
                id = id,
                onRedeemCodeClick = onRedeemCodeClick,
                onCopyUserId = onCopyUserId,
                onHelpClick = onHelpClick,
                onRateUsClick = onRateUsClick,
                onPrivacyPolicyClick = onPrivacyPolicyClick,
                onTermsOfServiceClick = onTermsOfServiceClick
            )
        }
        if (isAnonymous.not()) {
            Text(
                text = stringResource(R.string.delete_account),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(MaterialTheme.spacing.medium)
                    .clickable { onDeleteAccountClick() }
            )
            MedicineAIActionButton(
                text = stringResource(R.string.sign_out),
                isLoading = false,
                enabled = true,
                onClick = onSignOutClick
            )
        }
    }
}

@Composable
private fun ProfileHeader() {
    Text(
        text = stringResource(R.string.profile),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleLarge
    )
}

@Composable
private fun AccountStatusSection(
    isPremium: Boolean,
    creditCount: Short,
    onFreeCreditClick: () -> Unit
) {
    if (isPremium) {
        Text(
            text = stringResource(R.string.pro),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.shapes.large)
                .padding(MaterialTheme.spacing.medium)
        )
    } else {
        Column(
            modifier = Modifier
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.shapes.large)
                .clickable { onFreeCreditClick() }
                .padding(MaterialTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.free_account_type),
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(0.6f),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "$creditCount ${stringResource(id = R.string.credit)}",
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ProfileIcon() {
    Icon(
        imageVector = PersonIcon,
        contentDescription = stringResource(R.string.profile_icon_cd),
        modifier = Modifier
            .padding(MaterialTheme.spacing.medium)
            .size(48.dp)
    )
}

@Composable
private fun LanguageSection() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val context = LocalContext.current

        Text(
            text = stringResource(R.string.app_language),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

        Text(
            text = stringResource(R.string.language_info_msg),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

        val currentLanguage = Locale.getDefault().displayLanguage
        SettingItem(
            itemName = currentLanguage,
            icon = LanguageIcon,
            onClick = {
                val intent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS)
                val uri = Uri.fromParts("package", context.packageName, null)
                intent.data = uri
                startActivity(context, intent, null)
            }
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
    }
}

@Composable
fun AccountSection(isAnonymous: Boolean, onConvertToNormalUserClick: () -> Unit) {
    if (isAnonymous) {
        Text(
            text = stringResource(R.string.account),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
        Text(
            text = stringResource(R.string.anonymous_user_info_msg),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
        MedicineAIActionButton(
            text = stringResource(R.string.sign_up_from_anonymous),
            isLoading = false,
            enabled = true,
            shape = MaterialTheme.shapes.large,
            onClick = onConvertToNormalUserClick,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
    }
}

@Composable
private fun SettingsSection(
    id: String,
    onRedeemCodeClick: () -> Unit,
    onCopyUserId: () -> Unit,
    onHelpClick: () -> Unit,
    onRateUsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onTermsOfServiceClick: () -> Unit
) {
    Text(
        text = stringResource(R.string.settings),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onTertiaryContainer
    )
    Spacer(modifier = Modifier.height(MaterialTheme.spacing.smedium))

    SettingsList {
        SettingItem(
            itemName = stringResource(R.string.redeem_code),
            icon = RedeemIcon,
            isList = true,
            onClick = onRedeemCodeClick
        )
        SettingItem(
            itemName = stringResource(R.string.user_id),
            optionalText = id,
            icon = PersonIcon,
            endIcon = CopyIcon,
            isList = true,
            onClick = onCopyUserId,
        )
    }

    Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

    SettingsList {
        SettingItem(
            itemName = stringResource(R.string.help),
            icon = HelpIcon,
            isList = true,
            onClick = onHelpClick
        )
        SettingItem(
            itemName = stringResource(R.string.rate_us),
            icon = RateIcon,
            isList = true,
            onClick = onRateUsClick
        )
        SettingItem(
            itemName = stringResource(R.string.privacy_policy),
            icon = PrivacyPolicyIcon,
            isList = true,
            onClick = onPrivacyPolicyClick
        )
        SettingItem(
            itemName = stringResource(R.string.terms_of_service),
            icon = TermsOfServiceIcon,
            isList = true,
            onClick = onTermsOfServiceClick
        )
    }
}

@PreviewLightDark
@Composable
private fun ProfileContentPreview() {
    MedicineAITheme {
        ProfileContent(
            id = "123234234",
            isPremium = false,
            isAnonymous = true,
            creditCount = 10,
            onFreeCreditClick = {},
            onRedeemCodeClick = {},
            onCopyUserId = {},
            onHelpClick = {},
            onRateUsClick = {},
            onPrivacyPolicyClick = {},
            onTermsOfServiceClick = {},
            onDeleteAccountClick = {},
            onSignOutClick = {},
            onConvertToNormalUserClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun ProfileBottomSheetPreview() {
    MedicineAITheme {
        ProfileBottomSheet(
            id = "123234234",
            isExpanded = true,
            isPremium = false,
            isAnonymous = true,
            creditCount = 10,
            onDismiss = {},
            onUpgradeClick = {},
            onEnterRedeemCodeClick = {},
            onHelpClick = {},
            onRateUsClick = {},
            onPrivacyPolicyClick = {},
            onTermsOfServiceClick = {},
            onDeleteAccountClick = {},
            onSignOutClick = {},
            onConvertToNormalUserClick = {}
        )
    }
}