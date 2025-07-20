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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.home.presentation.components.icons.RedeemIcon
import com.burkido.home.presentation.extension.logBottomSheetDisplayed
import com.burkido.home.presentation.extension.logRedeemCodeClick
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.components.MedicineAITextField
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.core.analytics.LocalAnalyticsHelper
import com.medicineai.home.presentation.R

@Composable
fun RedeemCodeBottomSheet(
    isExpanded: Boolean,
    codeState: TextFieldState,
    isLoading: Boolean = false,
    onDismiss: () -> Unit,
    onRedeemClick: () -> Unit
) {
    val logger = LocalAnalyticsHelper.current
    
    if (isExpanded) {
        // Log that the redeem code bottom sheet is displayed
        logger.logBottomSheetDisplayed("redeem_code_sheet")
        logger.logRedeemCodeClick()
        
        val keyboardController = LocalSoftwareKeyboardController.current

        val onRedeemExplicitlyTriggered = {
            keyboardController?.hide()
            onRedeemClick()
        }

        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium)
            ) {
                MedicineAITextField(
                    state = codeState,
                    startIcon = RedeemIcon,
                    endIcon = null,
                    keyboardType = KeyboardType.Text,
                    onKeyboardAction = {
                        if (codeState.text.isNotEmpty()) {
                            onRedeemExplicitlyTriggered()
                        }
                    },
                    hint = stringResource(R.string.redeem_code_hint),
                    title = stringResource(R.string.redeem_code),
                    modifier = Modifier.fillMaxWidth()
                )
                MedicineAIActionButton(
                    text = stringResource(id = R.string.redeem_code),
                    isLoading = false,
                    enabled = codeState.text.isNotEmpty(),
                    onClick = onRedeemExplicitlyTriggered,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MaterialTheme.spacing.medium)
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RedeemCodeBottomSheetPreview() {
    MedicineAITheme {
        RedeemCodeBottomSheet(
            codeState = TextFieldState(),
            isExpanded = true,
            onDismiss = {},
            onRedeemClick = {}
        )
    }
}