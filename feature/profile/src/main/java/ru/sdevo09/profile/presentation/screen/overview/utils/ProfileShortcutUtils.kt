// Назначение: Преобразование данных для интерфейса ProfileShortcutUtils для профиля.
package ru.sdevo09.profile.presentation.screen.overview.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.profile.presentation.screen.overview.model.ProfileShortcutDisplay
import ru.sdevo09.profile.presentation.screen.overview.model.ProfileShortcutState

internal fun ProfileShortcutState.toDisplay(colors: ColorSchemeAlias): ProfileShortcutDisplay = when {
    !enabled -> ProfileShortcutDisplay(colors.other.surfacePressed, colors.text.secondary)  // ← сначала disabled
    quick -> ProfileShortcutDisplay(colors.other.noteLowBackground, colors.text.primary)
    else -> ProfileShortcutDisplay(colors.background.tertiary, colors.text.primary)
}
