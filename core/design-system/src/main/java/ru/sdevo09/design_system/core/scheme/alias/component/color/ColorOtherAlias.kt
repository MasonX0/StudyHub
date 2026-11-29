package ru.sdevo09.design_system.core.scheme.alias.component.color

import androidx.compose.ui.graphics.Color

interface ColorOtherAlias {
    val scrim: Color
    val scheduleLab: Color
    val labGlow: Color
    val successGlow: Color
    val loadingGlow: Color
    val surfacePressed: Color
    val successTint: Color
    val strongOutline: Color
    val legacyPurple: Color
    val systemBlue: Color
    val systemGray: Color
    val legacyDark: Color
    val legacyOnBadge: Color

    // Accent
    val accentTint: Color
    val accentPressed: Color
    val disabledForeground: Color
    val dateOutline: Color
    val accentPrimary: Color
    val accentSubtle: Color
    val accentOnAccent: Color

    // Border
    val borderDefault: Color
    val borderFocus: Color

    // Note
    val noteHigh: Color
    val noteHighBackground: Color
    val noteMedium: Color
    val noteMediumBackground: Color
    val noteLow: Color
    val noteLowBackground: Color

    // Success
    val successForeground: Color
    val successBackground: Color

    // Brand
    val brandNavy: Color
    val brandPeach: Color
}