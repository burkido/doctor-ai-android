package com.burkido.presentation.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.medicineai.core.presentation.designsystem.R

val MedicineAILogo: ImageVector
    @Composable
    get() = ImageVector.vectorResource(id = R.drawable.medicine_ai_logo)

val BoltIcon: ImageVector
    @Composable
    get() = ImageVector.vectorResource(id = R.drawable.ic_outline_bolt_24)

val ArrowBackIcon: ImageVector
    @Composable
    get() = ImageVector.vectorResource(id = R.drawable.ic_round_arrow_back_24)

val SendIcon: ImageVector
    @Composable
    get() = ImageVector.vectorResource(id = R.drawable.ic_round_send_24)

val DocumentScannerIcon: ImageVector
    @Composable
    get() = ImageVector.vectorResource(id = R.drawable.ic_outline_document_scanner_24)