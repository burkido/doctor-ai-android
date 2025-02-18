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
import androidx.compose.ui.util.trace
import androidx.core.content.ContextCompat.startActivity
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.home.presentation.R
import java.util.Locale

@Composable
fun ProfileBottomSheet(
    id: String,
    isExpanded: Boolean,
    isPremium: Boolean,
    creditCount: Int,
    onDismiss: () -> Unit,
    onFreeCreditClick: () -> Unit,
    onEnterRedeemCodeClick: () -> Unit,
    onHelpClick: () -> Unit,
    onRateUsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onTermsOfServiceClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var isRedeemCodeExpanded by remember { mutableStateOf(false) }
    val redeemCodeState = remember { TextFieldState() }

    if (isExpanded) {
        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.profile),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                if (isPremium) {
                    Text(
                        text = stringResource(R.string.pro),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(8.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clip(MaterialTheme.shapes.extraLarge)
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .clickable { onFreeCreditClick() }
                            .padding(
                                vertical = MaterialTheme.spacing.medium,
                                horizontal = MaterialTheme.spacing.large
                            )
                    ) {
                        Text(
                            text = stringResource(R.string.free_account_type),
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(0.6f),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Text(
                            text = "$creditCount ${stringResource(id = R.string.credits)}",
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
                Icon(
                    imageVector = BoltIcon, // TODO: Replace with a custom profile icon
                    contentDescription = stringResource(R.string.profile_icon_cd),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(MaterialTheme.spacing.medium)
                        .size(48.dp)
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Text(
                        text = stringResource(R.string.app_language),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    Text(
                        text = stringResource(R.string.language_info_msg),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    val currentLanguage = Locale.getDefault().displayLanguage
                    SettingItem(
                        languageName = currentLanguage,
                        icon = BoltIcon, // TODO: Replace with a language icon
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS)
                            val uri = Uri.fromParts("package", context.packageName, null)
                            intent.data = uri
                            startActivity(context, intent, null)
                        }
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                }
                Text(
                    text = stringResource(R.string.settings),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.smedium))
                SettingsList {
                    SettingItem(
                        languageName = stringResource(R.string.redeem_code),
                        icon = BoltIcon,
                        isList = true,
                        onClick = { isRedeemCodeExpanded = true }
                    )
                    SettingItem(
                        languageName = stringResource(R.string.user_id),
                        optionalText = id,
                        icon = BoltIcon,
                        endIcon = BoltIcon,
                        isList = true,
                        onClick = { clipboardManager.setText(AnnotatedString(id)) },
                    )
                }
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
                SettingsList {
                    SettingItem(
                        languageName = stringResource(R.string.help),
                        icon = BoltIcon,
                        isList = true,
                        onClick = { onHelpClick() }
                    )
                    SettingItem(
                        languageName = stringResource(R.string.rate_us),
                        icon = BoltIcon,
                        isList = true,
                        onClick = { onRateUsClick() }
                    )
                    SettingItem(
                        languageName = stringResource(R.string.privacy_policy),
                        icon = BoltIcon,
                        isList = true,
                        onClick = { onPrivacyPolicyClick() }
                    )
                    SettingItem(
                        languageName = stringResource(R.string.terms_of_service),
                        icon = BoltIcon,
                        isList = true,
                        onClick = { onTermsOfServiceClick() }
                    )
                }
                Spacer(Modifier.height(MaterialTheme.spacing.medium))
                MedicineAIActionButton(
                    text = stringResource(R.string.sign_out),
                    isLoading = false,
                    enabled = true,
                    onClick = onSignOutClick
                )
            }
        }
    }

    RedeemCodeBottomSheet(
        codeState = redeemCodeState,
        isExpanded = isRedeemCodeExpanded,
        onDismiss = { isRedeemCodeExpanded = false },
        onRedeemClick = { onEnterRedeemCodeClick() }
    )
}


@PreviewLightDark
@Composable
private fun ProfileBottomSheetPreview() {
    MedicineAITheme {
        ProfileBottomSheet(
            id = "123234234",
            isExpanded = true,
            isPremium = false,
            creditCount = 10,
            onDismiss = {},
            onFreeCreditClick = {},
            onEnterRedeemCodeClick = {},
            onHelpClick = {},
            onRateUsClick = {},
            onPrivacyPolicyClick = {},
            onTermsOfServiceClick = {},
            onSignOutClick = {}
        )
    }
}