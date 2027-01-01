package io.github.t605.tipcalculator

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark SaaS Glass: the same colours as the website's src/index.css.
object Glass {
    val Canvas = Color(0xFF0B1020)
    val Sunken = Color(0xFF111A2E)
    val Surface = Color(0xFF18253B)
    val Elevated = Color(0xFF22324B)
    val Border = Color(0xFF465A76)
    val Text = Color(0xFFF4F6FF)
    val Soft = Color(0xFFC1CCE0)
    val Muted = Color(0xFF9AA8C2)
    val Accent = Color(0xFF6497FF)
    val AccentSoftText = Color(0xFFBED4FF)
    val AccentStrong = Color(0xFF3D6BD6)
    val Violet = Color(0xFFA78BFA)
    val VioletStrong = Color(0xFF6D4FD8)
    val Danger = Color(0xFFE86E7B)
    val DangerSoft = Color(0xFFF5B4BC)
}

@Composable
fun TipTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Glass.Accent,
            background = Glass.Canvas,
            surface = Glass.Surface,
            surfaceContainer = Glass.Elevated,
            onBackground = Glass.Text,
            onSurface = Glass.Text,
        ),
        content = content,
    )
}
