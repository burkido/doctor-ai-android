package com.burkido.home.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.burkido.home.presentation.extension.logBottomSheetDisplayed
import com.burkido.home.presentation.extension.logInviteFriendClick
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.components.MedicineAITextField
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.core.analytics.LocalAnalyticsHelper
import com.medicineai.home.presentation.R

@Composable
fun InviteFriendBottomSheet(
    emailState: TextFieldState,
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    onInviteClick: () -> Unit,
    isInviteEmailSending: Boolean,
) {
    val logger = LocalAnalyticsHelper.current
    
    if (isExpanded) {
        // Log that the invite friend bottom sheet is displayed
        logger.logBottomSheetDisplayed("invite_friend_sheet")
        logger.logInviteFriendClick()
        
        val keyboardController = LocalSoftwareKeyboardController.current

        val onLoginExplicitlyTriggered = {
            keyboardController?.hide()
            onInviteClick()
        }

        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium)
            ) {
                MedicineAITextField(
                    state = emailState,
                    startIcon = BoltIcon,
                    endIcon = null,
                    keyboardType = KeyboardType.Email,
                    onKeyboardAction = {
                        if (emailState.text.isNotEmpty()) {
                            onLoginExplicitlyTriggered()
                        }
                    },
                    hint = stringResource(R.string.example_email),
                    title = stringResource(R.string.email),
                    modifier = Modifier.fillMaxWidth()
                )
                MedicineAIActionButton(
                    text = stringResource(id = R.string.invite),
                    isLoading = isInviteEmailSending,
                    enabled = emailState.text.isNotEmpty(),
                    onClick = onInviteClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MaterialTheme.spacing.medium)
                )
            }
        }
    }
}