package ru.sdevo09.learning.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class LearningActionDisplay(val background: Color, val foreground: Color)

internal fun LearningActionState.toDisplay(colors: ColorSchemeAlias): LearningActionDisplay = when {
    !enabled -> LearningActionDisplay(colors.other.surfacePressed, colors.text.secondary)  // ← сначала disabled
    quick -> LearningActionDisplay(colors.other.noteLowBackground, colors.text.primary)
    else -> LearningActionDisplay(colors.background.tertiary, colors.text.primary)
}