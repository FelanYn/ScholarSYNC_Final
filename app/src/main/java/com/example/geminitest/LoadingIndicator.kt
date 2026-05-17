package com.example.geminitest

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import androidx.compose.ui.tooling.preview.Preview

// Fallback implementation since ExperimentalMaterial3ExpressiveApi is not available in this version
@Composable
fun BottomLeftLoadingIndicator(
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomStart
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(start = 20.dp, bottom = 20.dp)
                    .size(32.dp),
                color = Color(0xFF5E3AA6)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBottomLeftLoadingIndicator() {
    BottomLeftLoadingIndicator(isLoading = true)
}
