package com.example.fitgym.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GymColors = darkColorScheme(
    primary = YellowHighlight,
    onPrimary = OnYellow,
    background = BackgroundDark,
    onBackground = TextWhite,
    surface = CardDark,
    onSurface = TextWhite,
    surfaceVariant = CardLight,
    onSurfaceVariant = MutedBlueGrey,
    outline = LineColor
)

@Composable
fun FitGymTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GymColors,
        typography = GymTypography,
        content = content
    )
}
