package com.burkido.presentation.designsystem.theme

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.medicineai.core.presentation.designsystem.R

// TODO: Decide if objects are needed

object MedicineAIICons {
   @DrawableRes val Bolt = R.drawable.ic_outline_bolt_24
}

val MedicineAILogo: ImageVector
    @Composable
    get() = ImageVector.vectorResource(id = R.drawable.medicine_ai_logo)

val BoltIcon: ImageVector
    @Composable
    get() = ImageVector.vectorResource(id = R.drawable.ic_outline_bolt_24)

