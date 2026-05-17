package com.example.geminitest

import androidx.compose.ui.platform.ComposeView

object LoadingIndicatorBridge {
    @JvmStatic
    fun setupLoadingIndicator(composeView: ComposeView, isLoading: Boolean) {
        composeView.setContent {
            BottomLeftLoadingIndicator(isLoading = isLoading)
        }
    }
}
