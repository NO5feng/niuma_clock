package com.example.niuma_clock.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.niuma_clock.ui.ClockBlue
import com.example.niuma_clock.ui.ClockBlueWash
import com.example.niuma_clock.ui.ClockCard
import com.example.niuma_clock.ui.ClockGoldWash
import com.example.niuma_clock.ui.ClockInk
import com.example.niuma_clock.ui.ClockLine
import com.example.niuma_clock.ui.ClockMuted
import com.example.niuma_clock.ui.ClockPaper

private val ClockColors = lightColorScheme(
    primary = ClockBlue,
    onPrimary = Color.White,
    primaryContainer = ClockBlueWash,
    onPrimaryContainer = ClockInk,
    secondary = ClockBlue,
    secondaryContainer = ClockGoldWash,
    onSecondaryContainer = ClockInk,
    background = ClockPaper,
    onBackground = ClockInk,
    surface = ClockCard,
    onSurface = ClockInk,
    surfaceVariant = ClockBlueWash,
    onSurfaceVariant = ClockMuted,
    outline = ClockMuted,
    outlineVariant = ClockLine
)

@Composable
fun Niuma_clockTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ClockColors, typography = Typography, content = content)
}
