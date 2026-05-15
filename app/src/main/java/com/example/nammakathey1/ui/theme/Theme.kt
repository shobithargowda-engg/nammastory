package com.example.nammakathey1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NammaColorScheme = lightColorScheme(
    primary = SaffronOrange,
    onPrimary = Color.White,
    primaryContainer = LightOrange,
    onPrimaryContainer = DarkBrown,
    secondary = GoldenYellow,
    onSecondary = DarkBrown,
    tertiary = ForestGreen,
    background = WarmCream,
    onBackground = DarkBrown,
    surface = Color.White,
    onSurface = DarkBrown,
    surfaceVariant = Color(0xFFF5F0E8),
    onSurfaceVariant = Color(0xFF6D4C41)
)

@Composable
fun Nammakathey1Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NammaColorScheme,
        typography = Typography,
        content = content
    )
}
