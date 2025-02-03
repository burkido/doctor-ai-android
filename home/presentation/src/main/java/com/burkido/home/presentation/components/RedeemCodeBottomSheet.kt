package com.burkido.home.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.components.MedicineAITextField
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.home.presentation.R

@Composable
fun RedeemCodeBottomSheet(
    codeState: TextFieldState,
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    onRedeemClick: () -> Unit,
) {
    if (isExpanded) {
        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium)
            ) {
                MedicineAITextField(
                    state = codeState,
                    startIcon = BoltIcon,
                    endIcon = null,
                    keyboardType = KeyboardType.Text,
                    hint = stringResource(R.string.enter_code),
                    title = stringResource(R.string.redeem_code),
                    modifier = Modifier.fillMaxWidth()
                )
                MedicineAIActionButton(
                    text = stringResource(id = R.string.use_code),
                    isLoading = false,
                    enabled = codeState.text.isNotEmpty(),
                    onClick = onRedeemClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MaterialTheme.spacing.medium)
                )
            }
        }
    }
}