package com.medicineai.paywall.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.adapty.ui.AdaptyPaywallScreen
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun PaywallRoute() {
    PaywallScreen()
}

@Composable
private fun PaywallScreen() {

}

@Preview
@Composable
fun PaywallPreview() {
    MedicineAITheme {
        PaywallScreen()
    }
}