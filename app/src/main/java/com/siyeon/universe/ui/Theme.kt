package com.siyeon.universe.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle

object SiyeonColors {
    val Ink = Color(0xFF4A3B73)
    val Purple = Color(0xFF5B4B8A)
    val SoftPurple = Color(0xFF7A68B0)
    val Lavender = Color(0xFF9B7BE0)
    val LavenderLight = Color(0xFFE6DAFF)
    val Sky = Color(0xFFCFE6F8)
    val Bezel = Color(0xFF1E1B24)
    val BezelLine = Color(0xFF3A3542)
    val HomeButton = Color(0xFF4A4553)
    val Pink = Color(0xFFFFD6E7)
    val Yellow = Color(0xFFFFF1B8)
    val Mint = Color(0xFFCFF5E7)
    val Blue = Color(0xFFD4E9FF)
    val Peach = Color(0xFFFFE0CC)
    val Red = Color(0xFFF0403C)
    val BatteryGreen = Color(0xFF7FD8A6)
    val BatteryLow = Color(0xFFFF6B8B)
}

/** Labels drawn over the wallpaper get a soft white glow so they stay readable. */
val GlowText = TextStyle(shadow = Shadow(color = Color.White, blurRadius = 10f))

@Composable
fun SiyeonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = SiyeonColors.Lavender,
            onPrimary = Color.White,
            secondary = SiyeonColors.Purple,
            background = SiyeonColors.Sky,
            surface = Color.White,
            onSurface = SiyeonColors.Ink,
            onBackground = SiyeonColors.Ink,
        ),
        content = content,
    )
}
