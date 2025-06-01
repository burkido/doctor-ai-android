package com.burkido.auth.presentation.register.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.auth.presentation.icons.GoogleIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun GoogleAuthenticationButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color.Black,
            disabledContentColor = Color.Gray,
            disabledContainerColor = Color.White
        ),
        shape = MaterialTheme.shapes.large,
        enabled = enabled,
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .fillMaxWidth()
            .height(48.dp)
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.alpha(if (isLoading) 0f else 1f)
            ) {
                Icon(
                    imageVector = GoogleIcon,
                    contentDescription = null,
                    tint = if (enabled) Color.Unspecified else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.medium))
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.Black,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
fun GoogleAuthenticationButtonPreview() {
    MedicineAITheme {
        GoogleAuthenticationButton(
            text = "Sign in with Google",
            onClick = {},
        )
    }
}

@PreviewLightDark
@Composable
fun GoogleAuthenticationButtonLoadingPreview() {
    MedicineAITheme {
        GoogleAuthenticationButton(
            text = "Sign in with Google",
            onClick = {},
            isLoading = true
        )
    }
}

@PreviewLightDark
@Composable
fun GoogleAuthenticationButtonNotEnabledPreview() {
    MedicineAITheme {
        GoogleAuthenticationButton(
            text = "Sign in with Google",
            onClick = {},
            enabled = false
        )
    }
}