package com.burkido.chat.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class BottomSheetHandler {
    var isCreditBottomSheetExpanded by mutableStateOf(false)
        private set
    
    var isChatRenameBottomSheetExpanded by mutableStateOf(false)
        private set
    
    var isImageSelectionBottomSheetExpanded by mutableStateOf(false)
        private set
    
    fun showCreditBottomSheet() {
        isCreditBottomSheetExpanded = true
    }
    
    fun hideCreditBottomSheet() {
        isCreditBottomSheetExpanded = false
    }
    
    fun showChatRenameBottomSheet() {
        isChatRenameBottomSheetExpanded = true
    }
    
    fun hideChatRenameBottomSheet() {
        isChatRenameBottomSheetExpanded = false
    }
    
    fun showImageSelectionBottomSheet() {
        isImageSelectionBottomSheetExpanded = true
    }
    
    fun hideImageSelectionBottomSheet() {
        isImageSelectionBottomSheetExpanded = false
    }
}

@Composable
fun rememberBottomSheetHandler(): BottomSheetHandler {
    return remember { BottomSheetHandler() }
}