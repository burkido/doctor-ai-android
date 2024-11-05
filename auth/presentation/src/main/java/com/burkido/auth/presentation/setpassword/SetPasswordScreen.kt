package com.burkido.auth.presentation.setpassword

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun SetPasswordRoute() {
    SetPasswordScreen()
}

@Composable
private fun SetPasswordScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Set Password Screen",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview
@Composable
fun SetPasswordPreview() {
    SetPasswordScreen()
}