package com.rentnear.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RentNearColors = lightColorScheme(
    primary = Color(0xFF00665E),
    onPrimary = Color.White,
    secondaryContainer = Color(0xFF99EEE4),
    onSecondaryContainer = Color(0xFF003732),
    background = Color(0xFFF4F6F7),
    surface = Color.White,
    onBackground = Color(0xFF172322),
    onSurface = Color(0xFF172322),
    onSurfaceVariant = Color(0xFF48605D),
)

@Composable
fun RentNearTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RentNearColors, content = content)
}
