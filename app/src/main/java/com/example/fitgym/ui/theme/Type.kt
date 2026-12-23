package com.example.fitgym.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.fitgym.R

/**
 * IBM Plex Sans Arabic from `res/font/` (regular/medium/semibold/bold).
 * There is no separate display face, so [DisplayFontFamily] is the same
 * family (bold weight at display sizes).
 */
val AppFontFamily: FontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

/** Display/headline font: Plex Arabic (no separate display face embedded). */
val DisplayFontFamily: FontFamily = AppFontFamily

private val base = Typography()

private fun TextStyle.appFont() = copy(fontFamily = AppFontFamily)
private fun TextStyle.displayFont() = copy(fontFamily = DisplayFontFamily)

val GymTypography = Typography(
    displayLarge = base.displayLarge.displayFont(),
    displayMedium = base.displayMedium.displayFont(),
    displaySmall = base.displaySmall.displayFont(),
    headlineLarge = base.headlineLarge.displayFont(),
    headlineMedium = base.headlineMedium.displayFont(),
    headlineSmall = base.headlineSmall.displayFont(),
    titleLarge = base.titleLarge.appFont(),
    titleMedium = base.titleMedium.appFont(),
    titleSmall = base.titleSmall.appFont(),
    bodyLarge = base.bodyLarge.appFont(),
    bodyMedium = base.bodyMedium.appFont(),
    bodySmall = base.bodySmall.appFont(),
    labelLarge = base.labelLarge.appFont(),
    labelMedium = base.labelMedium.appFont(),
    labelSmall = base.labelSmall.appFont()
)
