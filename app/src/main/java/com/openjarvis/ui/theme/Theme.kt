package com.openjarvis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object VoidColor {
    val Amber = Color(0xFFFFB74D)
    val BorderGlow = Color(0xFF7546C8)
    val BorderSubtle = Color(0xFF29243A)
    val Cyan = Color(0xFF4DD0E1)
    val Green = Color(0xFF69F0AE)
    val Red = Color(0xFFFF5252)
    val TextDisabled = Color(0xFF777386)
    val TextPrimary = Color(0xFFF5F2FF)
    val TextSecondary = Color(0xFFB5AEC7)
    val Violet = Color(0xFF9C6BFF)
    val VioletDim = Color(0xFF583A91)
    val Void600 = Color(0xFF514B60)
    val Void700 = Color(0xFF393346)
    val Void800 = Color(0xFF292435)
    val Void900 = Color(0xFF191622)
    val Void950 = Color(0xFF0D0B13)
}

private val JarvisDarkColors = darkColorScheme(
    primary = VoidColor.Violet,
    secondary = VoidColor.Cyan,
    background = VoidColor.Void950,
    surface = VoidColor.Void900,
    onPrimary = VoidColor.TextPrimary,
    onSecondary = VoidColor.Void950,
    onBackground = VoidColor.TextPrimary,
    onSurface = VoidColor.TextPrimary,
    error = VoidColor.Red
)

@Composable
fun OpenJarvisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JarvisDarkColors,
        content = content
    )
}
