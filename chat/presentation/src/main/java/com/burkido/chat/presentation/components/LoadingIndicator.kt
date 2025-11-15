package com.burkido.chat.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R

@Composable
fun LoadingIndicator() {
    AnimatedBlurryText(
        text = stringResource(R.string.thinking),
        modifier = Modifier.padding(
            horizontal = MaterialTheme.spacing.medium,
            vertical = MaterialTheme.spacing.small
        )
    )
}