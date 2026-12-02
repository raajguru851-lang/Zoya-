package com.example.aiassistant

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun AppTheme(dark: Boolean, accent: Color, content: @Composable () -> Unit) {
    val scheme = if (dark)
        darkColorScheme(primary = accent, background = Color(0xFF0F1115), surface = Color(0xFF1A1D24), onSurface = Color.White)
    else
        lightColorScheme(primary = accent, background = Color(0xFFF6F7FB), surface = Color.White, onSurface = Color(0xFF14161A))
    MaterialTheme(colorScheme = scheme, content = content)
}
