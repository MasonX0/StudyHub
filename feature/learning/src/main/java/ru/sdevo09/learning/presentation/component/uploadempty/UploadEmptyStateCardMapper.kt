package ru.sdevo09.learning.presentation.component.uploadempty

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal fun UploadEmptyStateCardState.toActionColors(colors: ColorSchemeAlias): Pair<Color, Color> =
    if (enabled) colors.other.accentSubtle to colors.other.accentPrimary
    else colors.other.noteLowBackground to colors.other.disabledForeground
