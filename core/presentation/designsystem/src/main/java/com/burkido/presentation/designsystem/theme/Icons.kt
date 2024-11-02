package com.burkido.presentation.designsystem.theme

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.medicineai.core.presentation.designsystem.R

object MedicineAIICons {
   @DrawableRes val Bolt = R.drawable.ic_outline_bolt_24
}

val BoltIcon: ImageVector
    @Composable
    get() = ImageVector.vectorResource(id = R.drawable.ic_outline_bolt_24)