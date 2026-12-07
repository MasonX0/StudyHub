// Назначение: Преобразование данных для интерфейса UploadEmptyStateCardUtils для профиля.
package ru.sdevo09.profile.presentation.screen.overview.utils

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.profile.presentation.screen.overview.model.UploadEmptyStateCardState

internal fun UploadEmptyStateCardState.toActionColors(colors: ColorSchemeAlias): Pair<Color, Color> =
    if (enabled) colors.other.accentSubtle to colors.other.accentPrimary
    else colors.other.noteLowBackground to colors.other.disabledForeground
