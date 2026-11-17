package ru.sdevo09.design_system.core.scheme.alias.component.color

import androidx.compose.ui.graphics.Color

interface ColorOtherAlias {
    // Accent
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